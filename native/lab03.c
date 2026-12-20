#include <jni.h>
#include <stdlib.h>
#include <stdint.h>
#include <string.h>
#include <signal.h>
#include "ru_nsu_glushko_lab03_NativeOps.h"

typedef struct { jlong value; } NativeBox;

JNIEXPORT jlong JNICALL Java_ru_nsu_glushko_lab03_NativeOps_allocate1Kb
  (JNIEnv *env, jclass cls) {
    (void)cls;
    void *memory = calloc(1, 1024);
    if (memory == NULL) {
        jclass error = (*env)->FindClass(env, "java/lang/OutOfMemoryError");
        if (error != NULL) (*env)->ThrowNew(env, error, "native calloc(1 KiB) failed");
        return 0;
    }
    return (jlong)(intptr_t)memory;
}

JNIEXPORT void JNICALL Java_ru_nsu_glushko_lab03_NativeOps_freeMemory
  (JNIEnv *env, jclass cls, jlong address) {
    (void)env; (void)cls;
    free((void *)(intptr_t)address);
}

JNIEXPORT jint JNICALL Java_ru_nsu_glushko_lab03_NativeOps_stringLength
  (JNIEnv *env, jclass cls, jstring value) {
    (void)cls;
    return value == NULL ? 0 : (*env)->GetStringLength(env, value);
}

static jlong nativeLevelThree(JNIEnv *env, jobject bean, jlong argument) {
    jclass type = (*env)->GetObjectClass(env, bean);
    if (type == NULL) return 0;
    jmethodID method = (*env)->GetMethodID(env, type, "calculate", "(J)J");
    if (method == NULL) {
        (*env)->DeleteLocalRef(env, type);
        return 0;
    }
    jlong result = (*env)->CallLongMethod(env, bean, method, argument);
    (*env)->DeleteLocalRef(env, type);
    return result;
}
static jlong nativeLevelTwo(JNIEnv *env, jobject bean, jlong argument) {
    return nativeLevelThree(env, bean, argument + 1);
}
static jlong nativeLevelOne(JNIEnv *env, jobject bean, jlong argument) {
    return nativeLevelTwo(env, bean, argument + 1);
}

JNIEXPORT jlong JNICALL Java_ru_nsu_glushko_lab03_NativeOps_callBeanMethod
  (JNIEnv *env, jclass cls, jobject bean, jlong argument) {
    (void)cls;
    if (bean == NULL) return 0;
    return nativeLevelOne(env, bean, argument);
}

JNIEXPORT void JNICALL Java_ru_nsu_glushko_lab03_NativeOps_updateBean
  (JNIEnv *env, jclass cls, jobject bean, jint number) {
    (void)cls;
    if (bean == NULL) return;
    jclass type = (*env)->GetObjectClass(env, bean);
    if (type == NULL) return;
    jfieldID field = (*env)->GetFieldID(env, type, "number", "I");
    if (field != NULL) (*env)->SetIntField(env, bean, field, number);
    (*env)->DeleteLocalRef(env, type);
}

static void failureLevelThree(JNIEnv *env) {
    jclass error = (*env)->FindClass(env, "java/lang/IllegalStateException");
    if (error != NULL) (*env)->ThrowNew(env, error, "controlled failure from nativeLevelThree");
}
static void failureLevelTwo(JNIEnv *env) { failureLevelThree(env); }
static void failureLevelOne(JNIEnv *env) { failureLevelTwo(env); }

JNIEXPORT void JNICALL Java_ru_nsu_glushko_lab03_NativeOps_nativeFailureDemo
  (JNIEnv *env, jclass cls) {
    (void)cls;
    failureLevelOne(env);
}

#if defined(__GNUC__)
__attribute__((noinline))
#endif
static void crashLevelThree(void) {
    /* Raise a synchronous fatal signal inside native frames so HotSpot records hs_err_pid and a C backtrace. */
    (void)raise(SIGSEGV);
    _Exit(128 + SIGSEGV);
}
#if defined(__GNUC__)
__attribute__((noinline))
#endif
static void crashLevelTwo(void) { crashLevelThree(); }
#if defined(__GNUC__)
__attribute__((noinline))
#endif
static void crashLevelOne(void) { crashLevelTwo(); }

JNIEXPORT void JNICALL Java_ru_nsu_glushko_lab03_NativeOps_nativeCrashDemo
  (JNIEnv *env, jclass cls) {
    (void)env; (void)cls;
    crashLevelOne();
}

JNIEXPORT jlong JNICALL Java_ru_nsu_glushko_lab03_NativeOps_createBox
  (JNIEnv *env, jclass cls, jlong value) {
    (void)cls;
    NativeBox *box = malloc(sizeof(*box));
    if (box == NULL) {
        jclass error = (*env)->FindClass(env, "java/lang/OutOfMemoryError");
        if (error != NULL) (*env)->ThrowNew(env, error, "native box allocation failed");
        return 0;
    }
    box->value = value;
    return (jlong)(intptr_t)box;
}

JNIEXPORT jlong JNICALL Java_ru_nsu_glushko_lab03_NativeOps_readBox
  (JNIEnv *env, jclass cls, jlong address) {
    (void)env; (void)cls;
    NativeBox *box = (NativeBox *)(intptr_t)address;
    return box == NULL ? 0 : box->value;
}

JNIEXPORT void JNICALL Java_ru_nsu_glushko_lab03_NativeOps_freeBox
  (JNIEnv *env, jclass cls, jlong address) {
    (void)env; (void)cls;
    free((void *)(intptr_t)address);
}

JNIEXPORT void JNICALL Java_ru_nsu_glushko_lab03_NativeOps_dangerousAllocate
  (JNIEnv *env, jclass cls) {
    (void)cls;
    for (;;) {
        void *memory = malloc(1024 * 1024);
        if (memory == NULL) {
            jclass error = (*env)->FindClass(env, "java/lang/OutOfMemoryError");
            if (error != NULL) (*env)->ThrowNew(env, error, "native allocation exhausted process memory");
            return;
        }
        /* Touch every page so the process commits the allocation; intentionally never free it. */
        memset(memory, 0xA5, 1024 * 1024);
    }
}
