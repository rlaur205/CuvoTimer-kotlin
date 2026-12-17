cmake_minimum_required(VERSION 3.22.1)
project(cuvo_square_one LANGUAGES CXX)

add_library(cuvo_square_one SHARED
    SquareOneCore.cpp SquareOneJNI.cpp
    MezclasCiegasCore.cpp MezclasCiegasJNI.cpp
    FTOCore.cpp FTOJNI.cpp
)
target_compile_features(cuvo_square_one PRIVATE cxx_std_20)
target_compile_options(cuvo_square_one PRIVATE -O2)
