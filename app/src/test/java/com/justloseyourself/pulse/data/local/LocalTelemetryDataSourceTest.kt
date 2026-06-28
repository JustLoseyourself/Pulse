package com.justloseyourself.pulse.data.local

import org.junit.Ignore
import org.junit.Test

class LocalTelemetryDataSourceTest {

    @Test
    @Ignore(
        "Reading from android assets requires Robolectric or an instrumented test. " +
            "Robolectric was deliberately not added to keep the dependency surface lean for " +
            "this single edge case; the asset read path is covered indirectly through " +
            "TelemetryRepositoryImplTest (mapping pipeline) plus the happy-path UI test in " +
            "commit 9 (real LocalTelemetryDataSource through Hilt).",
    )
    fun `asset read path is covered indirectly via repo tests and the UI test`() {
        // intentionally empty
    }
}
