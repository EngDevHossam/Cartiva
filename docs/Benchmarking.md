# Performance checks

The app includes a hand-authored starter profile in app/src/main/baseline-prof.txt. The benchmark build uses release settings, profileable mode and a local debug signature for testing. Do not publish that build. Use an English-language physical device with API 33 or higher for the instructions below.

    ./gradlew :app:assembleBenchmark :benchmark:assembleBenchmark
    ./gradlew -PenableBenchmark=true :benchmark:connectedBenchmarkAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.rmztech.commerce.benchmark.ProfileGenerator

Collect the generated baseline profile text from the connected test additional outputs under benchmark/build/outputs. Review the generated rules and replace the starter text with the device result. Rebuild before comparing the compilation modes.

    ./gradlew -PenableBenchmark=true :benchmark:connectedBenchmarkAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.rmztech.commerce.benchmark.StartupBenchmark

The suite compares five cold starts without compilation and with a required baseline profile. A separate case records frame timings during four swipes. Compare runs under the same thermal and network conditions. No hardware timings are claimed in this repository.
