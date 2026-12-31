use crate::{data::REVISION, Plan, CAP};
use jni_sys::{jboolean, jclass, jint, jintArray, jlong, jlongArray, JNIEnv, JNI_FALSE, JNI_TRUE};

#[no_mangle]
pub extern "system" fn Java_com_shatteredpixel_shatteredpixeldungeon_custom_seedfinder_SeedLens_revision(
    _: *mut JNIEnv,
    _: jclass,
) -> jlong {
    REVISION
}

// Arrays are copied before searching. Do not pin the Java heap or retain JNI
// references across calls; cancelling a finder only needs to join its batches.
#[no_mangle]
pub unsafe extern "system" fn Java_com_shatteredpixel_shatteredpixeldungeon_custom_seedfinder_SeedLens_search(
    env: *mut JNIEnv,
    _: jclass,
    query: jintArray,
    ids: jlongArray,
    count: jint,
    out: jlongArray,
) -> jboolean {
    std::panic::catch_unwind(|| {
        if query.is_null() || ids.is_null() || out.is_null() || count <= 0 {
            return JNI_FALSE;
        }
        let jni = &**env;
        let len = jni.GetArrayLength.unwrap();
        let size = len(env, query);
        if len(env, ids) < count || len(env, out) < 8 {
            return JNI_FALSE;
        }
        let mut words = vec![0; size as usize];
        jni.GetIntArrayRegion.unwrap()(env, query, 0, size, words.as_mut_ptr());
        if jni.ExceptionCheck.unwrap()(env) != JNI_FALSE {
            return JNI_FALSE;
        }
        let Some(plan) = Plan::decode(&words) else {
            return JNI_FALSE;
        };
        let mut seeds = vec![0; count as usize];
        jni.GetLongArrayRegion.unwrap()(env, ids, 0, count, seeds.as_mut_ptr());
        if jni.ExceptionCheck.unwrap()(env) != JNI_FALSE || seeds.iter().any(|&s| s as u64 >= CAP) {
            return JNI_FALSE;
        }
        let result = plan.batch(&seeds);
        jni.SetLongArrayRegion.unwrap()(env, out, 0, result.len() as jint, result.as_ptr());
        JNI_TRUE
    })
    .unwrap_or(JNI_FALSE)
}
