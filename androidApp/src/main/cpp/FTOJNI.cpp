#include "FTOCore.h"

#include <array>
#include <jni.h>

namespace {

struct ConsultaCancelacion {
    JNIEnv *env;
    jobject consulta;
    jmethodID metodo;

    static bool activa(void *contexto) {
        const auto& consulta = *static_cast<ConsultaCancelacion *>(contexto);
        const auto cancelado = consulta.env->CallBooleanMethod(consulta.consulta, consulta.metodo);
        return cancelado || consulta.env->ExceptionCheck();
    }
};

}  // namespace

extern "C" JNIEXPORT jstring JNICALL
Java_org_example_project_domain_GeneradorFTO_generarNativo(JNIEnv *env, jobject,
                                                         jlongArray semillas, jobject cancelar) {
    if (!semillas || env->GetArrayLength(semillas) != 4 || !cancelar) return nullptr;
    const auto clase = env->GetObjectClass(cancelar);
    if (!clase) return nullptr;
    const auto metodo = env->GetMethodID(clase, "getAsBoolean", "()Z");
    if (!metodo) return nullptr;

    std::array<jlong, 4> palabras;
    env->GetLongArrayRegion(semillas, 0, palabras.size(), palabras.data());
    if (env->ExceptionCheck()) return nullptr;
    const std::array<uint64_t, 4> entropia{uint64_t(palabras[0]), uint64_t(palabras[1]),
                                           uint64_t(palabras[2]), uint64_t(palabras[3])};
    ConsultaCancelacion consulta{env, cancelar, metodo};
    char salida[256];
    const auto estado = cuvo_fto_generar(entropia.data(), ConsultaCancelacion::activa,
                                         &consulta, salida, sizeof(salida));
    return estado == 1 ? env->NewStringUTF(salida) : nullptr;
}
