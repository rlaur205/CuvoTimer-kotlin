#include "SquareOneCore.h"
#include <jni.h>

namespace {

struct CancelacionJNI {
    JNIEnv *env;
    jobject consulta;
    jmethodID metodo;
};

bool cancelado(void *contexto) {
    auto &consulta = *static_cast<CancelacionJNI *>(contexto);
    const auto cancelado = consulta.env->CallBooleanMethod(consulta.consulta, consulta.metodo);
    return cancelado || consulta.env->ExceptionCheck();
}

} // namespace

extern "C" JNIEXPORT jboolean JNICALL
Java_org_example_project_domain_GeneradorSquareOne_cargarNativo(JNIEnv *env, jobject, jbyteArray datos) {
    const auto cantidad = env->GetArrayLength(datos);
    auto *bytes = env->GetByteArrayElements(datos, nullptr);
    if (!bytes) return JNI_FALSE;
    const auto cargado = cuvo_sq1_cargar(reinterpret_cast<const uint8_t *>(bytes), cantidad);
    env->ReleaseByteArrayElements(datos, bytes, JNI_ABORT);
    return cargado ? JNI_TRUE : JNI_FALSE;
}

extern "C" JNIEXPORT jstring JNICALL
Java_org_example_project_domain_GeneradorSquareOne_generarNativo(JNIEnv *env, jobject,
                                                                 jlong semilla, jobject consulta) {
    const auto clase = env->GetObjectClass(consulta);
    if (!clase) return nullptr;
    const auto metodo = env->GetMethodID(clase, "getAsBoolean", "()Z");
    if (!metodo) return nullptr;
    CancelacionJNI contexto{env, consulta, metodo};
    char salida[1024];
    const auto estado = cuvo_sq1_generar(static_cast<uint64_t>(semilla), cancelado, &contexto,
                                         salida, sizeof(salida));
    return estado == 1 ? env->NewStringUTF(salida) : nullptr;
}
