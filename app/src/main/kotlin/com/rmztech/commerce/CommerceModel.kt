package com.rmztech.commerce

import android.app.Application
import android.content.Context
import androidx.work.*
import dagger.hilt.EntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import com.rmztech.commerce.domain.*
import com.rmztech.commerce.common.*
import javax.inject.Inject

@HiltViewModel
class CommerceModel @Inject constructor(
    observe: ObserveShop, refresh: RefreshCatalog, find: FindProducts,
    update: UpdateBasket, toggle: ToggleFavorite, place: PlaceOrder
) : ShopModel(observe, refresh, find, update, toggle, place)
