package com.rmztech.commerce

import androidx.lifecycle.viewModelScope
import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FeatureStateTest {
    @Test fun latestSearchWinsAfter300ms() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val vm = SearchViewModel(SavedStateHandle())
            vm.onAction(SearchUiAction.Text("S"))
            advanceTimeBy(200)
            vm.onAction(SearchUiAction.Text("Sage"))
            advanceTimeBy(299)
            assertEquals("", vm.state.value.applied)
            advanceTimeBy(1)
            runCurrent()
            assertEquals("Sage", vm.state.value.applied)
            vm.onAction(SearchUiAction.Text(""))
            runCurrent()
            assertEquals("", vm.state.value.applied)
            vm.viewModelScope.cancel()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test fun checkoutAndCatalogStatesAreIndependent() {
        val promo = CartViewModel(SavedStateHandle())
        promo.onAction(CartUiAction.Apply("invalid"))
        assertTrue(promo.state.value.invalid)
        promo.onAction(CartUiAction.Apply(" save10 "))
        assertFalse(promo.state.value.invalid)
        val state = SavedStateHandle()
        HomeViewModel(state).onAction(HomeUiAction.SelectCategory("Tech"))
        assertEquals("Tech", HomeViewModel(state).state.value.category)
    }

    @Test fun deliveryDraftIsBoundedAndCanBeCancelled() {
        val vm = DeliveryViewModel(SavedStateHandle())
        vm.onAction(DeliveryUiAction.Open(""))
        vm.onAction(DeliveryUiAction.Edit("x".repeat(200)))
        assertEquals(150, vm.state.value.draft?.length)
        vm.onAction(DeliveryUiAction.Close)
        assertFalse(vm.state.value.open)
    }
}
