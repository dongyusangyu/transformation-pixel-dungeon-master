package com.shatteredpixel.shatteredpixeldungeon.custom.dict;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.AgentMinMenuRow;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Point;
import com.watabou.utils.RectF;
import com.watabou.utils.DeviceCompat;

import java.util.ArrayList;

/** The searchable dictionary content used by both the Journal tab and its window wrapper. */
public class DictionaryPane extends Component {

    private static final int GAP = 2;
    private static final int SEARCH_HEIGHT = 16;
    private static final int CONTROL_HEIGHT = 16;
    private static final int ICON_BOX = 18;
    private static final int ICON_LIMIT = 16;
    private static final int MIN_ROW_HEIGHT = 20;
    private static final int PREVIEW_HEIGHT = 26;
    private static final float DETAIL_HEIGHT_RATIO = 0.888f;

    private final ArrayList<DictionaryIndex.Result> visibleResults = new ArrayList<>();
    private DictionaryJournal category;
    private String section = DictionaryIndex.ALL;
    private ViewMode viewMode = ViewMode.ALL;
    private String query = "";

    private RedButton searchButton;
    private RedButton categoryButton;
    private RedButton sectionButton;
    private RedButton viewButton;
    private RenderedTextBlock status;
    private ScrollPane resultPane;
    private Component resultContent;
    private Window childWindow;

    @Override
    protected void createChildren() {
        searchButton = new RedButton(Messages.get(DictionaryPane.class, "search"), 7) {
            @Override
            protected void onClick() {
                WndTextInput input = new WndTextInput(
                        Messages.get(DictionaryPane.class, "search"), Messages.get(DictionaryPane.class, "prompt"), query, 40, false, Messages.get(DictionaryPane.class, "find"), Messages.get(DictionaryPane.class, "cancel")) {
                    @Override
                    public void onSelect(boolean positive, String text) {
                        if (positive) {
                            query = text == null ? "" : text.trim();
                            updateList();
                        }
                    }
                };
                input.agentMinCliExpose("journal.dictionary.query", "cancel");
                childWindow = input;
                ShatteredPixelDungeon.scene().addToFront(input);
            }
        };
        searchButton.agentMinControlId("journal.dictionary.search");
        add(searchButton);

        categoryButton = new RedButton(Messages.get(DictionaryPane.class, "category"), 6) {
            @Override
            protected void onClick() {
                showFilterWindow(new WndDictionaryCategoryPicker(DictionaryPane.this));
            }
        };
        categoryButton.agentMinControlId("journal.dictionary.category");
        add(categoryButton);

        sectionButton = new RedButton(Messages.get(DictionaryPane.class, "section"), 6) {
            @Override
            protected void onClick() {
                showFilterWindow(new WndDictionarySectionPicker(DictionaryPane.this));
            }
        };
        sectionButton.agentMinControlId("journal.dictionary.section");
        add(sectionButton);

        viewButton = new RedButton(Messages.get(DictionaryPane.class, "view_all"), 6) {
            @Override
            protected void onClick() {
                viewMode = viewMode.next();
                updateList();
            }
        };
        viewButton.agentMinControlId("journal.dictionary.view");
        add(viewButton);

        status = PixelScene.renderTextBlock(6);
        status.hardlight(Window.TITLE_COLOR);
        add(status);

        resultContent = new Component();
        resultPane = new ScrollPane(resultContent) {
            @Override
            public void onClick(float x, float y) {
                for (DictionaryResultItem item : visibleItems()) {
                    if (item.onClick(x, y)) {
                        break;
                    }
                }
            }
        };
        add(resultPane);
    }

    public void updateList() {
        if (width <= 0 || height <= 0) {
            return;
        }

        IndexedDictBook.HISTORY.load();
        visibleResults.clear();
        visibleResults.addAll(DictionaryIndex.localized().search(query, category, section));
        if (viewMode == ViewMode.FAVORITES) {
            visibleResults.removeIf(result -> !IndexedDictBook.HISTORY.favorites.contains(result.entry.key));
        } else if (viewMode == ViewMode.RECENT) {
            visibleResults.removeIf(result -> !IndexedDictBook.HISTORY.recent.contains(result.entry.key));
            visibleResults.sort((left, right) -> Integer.compare(
                    IndexedDictBook.HISTORY.recent.indexOf(left.entry.key),
                    IndexedDictBook.HISTORY.recent.indexOf(right.entry.key)));
        }

        categoryButton.text(WndDictionaryIndex.categoryLabel(category));
        sectionButton.text(sectionLabel(section));
        viewButton.text(Messages.get(DictionaryPane.class, "view_" + viewMode.name()));
        searchButton.text(searchLabel());
        status.text(Messages.get(DictionaryPane.class, "count", visibleResults.size()));
        layout();

        clearResultContent();
        float position = 0;
        for (DictionaryIndex.Result result : visibleResults) {
            DictionaryResultItem item = new DictionaryResultItem(result);
            item.setRect(0, position, resultPane.width(), item.preferredHeight(resultPane.width()));
            resultContent.add(item);
            position += item.height();
        }
        resultContent.setSize(resultPane.width(), Math.max(resultPane.height(), position));
        resultPane.setSize(resultPane.width(), resultPane.height());
        resultPane.scrollTo(0, 0);
    }

    @Override
    public void layout() {
        super.layout();
        if (searchButton == null || width <= 0 || height <= 0) {
            return;
        }

        searchButton.setRect(x + GAP, y + GAP, width - GAP * 2, SEARCH_HEIGHT);
        float top = y + GAP + SEARCH_HEIGHT + GAP;
        float buttonWidth = (width - GAP * 4) / 3f;
        categoryButton.setRect(x + GAP, top, buttonWidth, CONTROL_HEIGHT);
        sectionButton.setRect(categoryButton.right() + GAP, top, buttonWidth, CONTROL_HEIGHT);
        viewButton.setRect(sectionButton.right() + GAP, top, buttonWidth, CONTROL_HEIGHT);
        status.setPos(x + GAP, top + CONTROL_HEIGHT + 1);

        float listTop = status.bottom() + 1;
        float listHeight = Math.max(1, y + height - listTop);
        resultPane.setRect(x, listTop, width, listHeight);
    }

    private void showDetail(DictionaryIndex.Entry entry) {
        IndexedDictBook.HISTORY.load();
        IndexedDictBook.HISTORY.read(entry.key);
        if (DeviceCompat.isDesktop()) {
            showFilterWindow(new WndDictionaryDetail(entry));
        } else {
            // Preserve the former inline frame, but give it a window's modal input handling.
            float detailHeight = Math.max(40,
                    Math.min(resultPane.height() - 1, resultPane.height() * DETAIL_HEIGHT_RATIO));
            Point origin = camera().cameraToScreen(x + 1, resultPane.top() + 1);
            showFilterWindow(new WndDictionaryDetail(entry, new RectF(origin.x, origin.y,
                    origin.x + Math.max(1, width - 2) * camera().zoom,
                    origin.y + detailHeight * camera().zoom)));
        }
    }

    private void showFilterWindow(Window window) {
        childWindow = window;
        if (ShatteredPixelDungeon.scene() instanceof GameScene) {
            GameScene.show(window);
        } else if (ShatteredPixelDungeon.scene() != null) {
            ShatteredPixelDungeon.scene().addToFront(window);
        }
    }

    public boolean agentMinCliOwns(Window window) {
        return window != null && window == childWindow;
    }

    public ScrollPane agentMinCliScrollPane() {
        return resultPane;
    }

    public ArrayList<DictionaryResultItem> agentMinCliVisibleRows() {
        ArrayList<DictionaryResultItem> rows = new ArrayList<>();
        if (!isVisible() || resultContent.camera == null) return rows;
        float top = resultContent.camera.scroll.y;
        float bottom = top + resultContent.camera.height;
        ArrayList<Gizmo> members = resultContent.members;
        // Rows are laid out in order without gaps or other content.
        int low = 0, high = members.size();
        while (low < high) {
            int middle = (low + high) >>> 1;
            if (((DictionaryResultItem) members.get(middle)).top() < top) low = middle + 1;
            else high = middle;
        }
        for (int i = low; i < members.size(); i++) {
            DictionaryResultItem row = (DictionaryResultItem) members.get(i);
            if (row.bottom() > bottom) break;
            rows.add(row);
        }
        return rows;
    }

    private void clearResultContent() {
        if (resultContent.members != null) {
            for (Gizmo member : resultContent.members) {
                if (member != null) {
                    member.destroy();
                }
            }
        }
        resultContent.clear();
    }

    private ArrayList<DictionaryResultItem> visibleItems() {
        ArrayList<DictionaryResultItem> items = new ArrayList<>();
        for (Gizmo member : resultContent.members) {
            if (member instanceof DictionaryResultItem) {
                items.add((DictionaryResultItem) member);
            }
        }
        return items;
    }

    void setSection(String section) {
        this.section = section == null ? DictionaryIndex.ALL : section;
        updateList();
    }

    private String searchLabel() {
        if (query.length() == 0) {
            return Messages.get(DictionaryPane.class, "search");
        }
        return query.length() > 8 ? query.substring(0, 8) + "..." : query;
    }

    void setCategory(DictionaryJournal category) {
        this.category = category;
        this.section = DictionaryIndex.ALL;
        updateList();
    }

    static String sectionLabel(String section) {
        return Messages.get(DictionaryPane.class, "section_" + section);
    }

    public static class LayoutSpec {
        public final int width;
        public final int height;
        public final int resultTop;
        public final int previewHeight;

        private LayoutSpec(boolean landscape, boolean desktop) {
            width = WndDictionaryIndex.widthFor(landscape, desktop);
            height = landscape ? WndDictionaryIndex.LANDSCAPE_HEIGHT : WndDictionaryIndex.PORTRAIT_HEIGHT;
            resultTop = GAP + SEARCH_HEIGHT + GAP + CONTROL_HEIGHT + 1 + 7;
            previewHeight = PREVIEW_HEIGHT;
        }
    }

    public static LayoutSpec layoutSpec(boolean landscape) {
        return layoutSpec(landscape, false);
    }

    public static LayoutSpec layoutSpec(boolean landscape, boolean desktop) {
        return new LayoutSpec(landscape, desktop);
    }

    public class DictionaryResultItem extends Component implements AgentMinMenuRow {
        private final DictionaryIndex.Result result;
        private final Image icon;
        private final RenderedTextBlock title;
        private final ColorBlock line;

        private DictionaryResultItem(DictionaryIndex.Result result) {
            this.result = result;
            icon = DictSpriteSheet.createImage(result.entry.imageSheet);
            title = PixelScene.renderTextBlock(7);
            title.text(result.entry.title);
            title.hardlight(Window.TITLE_COLOR);
            line = new ColorBlock(1, 1, 0xFF222222);
            add(icon);
            add(title);
            add(line);

            scaleIcon(icon, ICON_LIMIT);
        }

        private float preferredHeight(float availableWidth) {
            int textWidth = Math.max(1, (int) availableWidth - ICON_BOX - 2);
            title.maxWidth(textWidth);
            return Math.max(MIN_ROW_HEIGHT, Math.max(icon.height(), title.height()) + 4);
        }

        @Override
        protected void layout() {
            icon.x = x + (ICON_BOX - icon.width()) / 2f;
            icon.y = y + (height - icon.height()) / 2f;
            PixelScene.align(icon);

            title.maxWidth(Math.max(1, (int) width - ICON_BOX - 2));
            title.setPos(x + ICON_BOX, y + (height - title.height()) / 2f);
            PixelScene.align(title);
            line.x = x;
            line.y = y + height - 1;
            line.size(width, 1);
        }

        private boolean onClick(float clickX, float clickY) {
            if (inside(clickX, clickY)) {
                open();
                return true;
            }
            return false;
        }

        @Override public String agentMinCliId() { return "journal.dictionary.entry." + result.entry.key; }
        @Override public String agentMinCliText() { return result.entry.title; }

        @Override public boolean agentMinCliAvailable() {
            return exists && parent == resultContent && isVisible() && isActive() && resultContent.camera != null
                    && top() >= resultContent.camera.scroll.y
                    && bottom() <= resultContent.camera.scroll.y + resultContent.camera.height;
        }

        @Override public void agentMinCliOpen() {
            if (!agentMinCliAvailable()) throw new IllegalStateException("CONTROL_UNAVAILABLE");
            open();
        }

        private void open() { showDetail(result.entry); }
    }

    private static void scaleIcon(Image icon, float limit) {
        if (icon.width > 0 && icon.height > 0) {
            float scale = Math.min(1f, Math.min(limit / icon.width, limit / icon.height));
            icon.scale.set(scale);
        }
    }

    private enum ViewMode {
        ALL, FAVORITES, RECENT;

        private ViewMode next() {
            ViewMode[] values = values();
            return values[(ordinal() + 1) % values.length];
        }
    }
}
