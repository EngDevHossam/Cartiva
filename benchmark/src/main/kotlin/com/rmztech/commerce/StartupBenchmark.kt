package com.rmztech.commerce.benchmark

import androidx.benchmark.macro.*
import androidx.benchmark.macro.junit4.*
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test

const val TARGET = "com.rmztech.commerce"

class StartupBenchmark {
    @get:Rule val benchmark = MacrobenchmarkRule()

    private fun cold(mode: CompilationMode) = benchmark.measureRepeated(
        packageName = TARGET, metrics = listOf(StartupTimingMetric()), compilationMode = mode,
        iterations = 5, startupMode = StartupMode.COLD, setupBlock = { pressHome() }
    ) { startActivityAndWait() }

    @Test fun noCompilation() = cold(CompilationMode.None())
    @Test fun withProfile() = cold(CompilationMode.Partial(baselineProfileMode = BaselineProfileMode.Require))

    @Test fun scroll() = benchmark.measureRepeated(
        packageName = TARGET, metrics = listOf(FrameTimingMetric()), iterations = 3,
        setupBlock = { startActivityAndWait() }
    ) {
        val x = device.displayWidth / 2
        repeat(4) { device.swipe(x, device.displayHeight * 3 / 4, x, device.displayHeight / 4, 25) }
    }
}

class ProfileGenerator {
    @get:Rule val profile = BaselineProfileRule()
    @Test fun generate() = profile.collect(packageName = TARGET) {
        pressHome()
        startActivityAndWait()
        device.wait(Until.findObject(By.textContains("Shop now")), 5000)?.click()
        device.waitForIdle()
        device.pressBack()
    }
}
