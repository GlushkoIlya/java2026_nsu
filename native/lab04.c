#include <jni.h>
#include <stdint.h>
#include <stdlib.h>
#include "ru_nsu_glushko_lab04_NativeMatrix.h"

typedef struct {
    jint dimension;
    jdouble *elements;
} NativeMatrix;

static void release_matrix(NativeMatrix *matrix) {
    free(matrix->elements);
    matrix->elements = NULL;
}

JNIEXPORT jdoubleArray JNICALL Java_ru_nsu_glushko_lab04_NativeMatrix_multiply
  (JNIEnv *env, jclass cls, jdoubleArray left, jdoubleArray right, jint n) {
    (void)cls;
    if (left == NULL || right == NULL || n <= 0) return NULL;
    jlong cells = (jlong)n * (jlong)n;
    if (cells > INT32_MAX || (*env)->GetArrayLength(env, left) != cells
            || (*env)->GetArrayLength(env, right) != cells) return NULL;

    NativeMatrix a = {n, calloc((size_t)cells, sizeof(jdouble))};
    NativeMatrix b = {n, calloc((size_t)cells, sizeof(jdouble))};
    NativeMatrix result = {n, calloc((size_t)cells, sizeof(jdouble))};
    if (a.elements == NULL || b.elements == NULL || result.elements == NULL) {
        release_matrix(&a); release_matrix(&b); release_matrix(&result);
        jclass error = (*env)->FindClass(env, "java/lang/OutOfMemoryError");
        if (error != NULL) (*env)->ThrowNew(env, error, "C matrix allocation failed");
        return NULL;
    }

    (*env)->GetDoubleArrayRegion(env, left, 0, (jsize)cells, a.elements);
    if ((*env)->ExceptionCheck(env)) goto cleanup;
    (*env)->GetDoubleArrayRegion(env, right, 0, (jsize)cells, b.elements);
    if ((*env)->ExceptionCheck(env)) goto cleanup;

    for (jint i = 0; i < n; ++i) {
        for (jint k = 0; k < n; ++k) {
            const jdouble factor = a.elements[(jlong)i * a.dimension + k];
            for (jint j = 0; j < n; ++j) {
                result.elements[(jlong)i * result.dimension + j] +=
                    factor * b.elements[(jlong)k * b.dimension + j];
            }
        }
    }

    {
        jdoubleArray output = (*env)->NewDoubleArray(env, (jsize)cells);
        if (output != NULL) (*env)->SetDoubleArrayRegion(env, output, 0, (jsize)cells, result.elements);
        release_matrix(&a); release_matrix(&b); release_matrix(&result);
        return output;
    }

cleanup:
    release_matrix(&a); release_matrix(&b); release_matrix(&result);
    return NULL;
}
