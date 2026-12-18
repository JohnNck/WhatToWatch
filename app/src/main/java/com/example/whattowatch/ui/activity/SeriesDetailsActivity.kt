package com.example.whattowatch.ui.activity

import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SeriesDetailsActivity : CatalogDetailsActivity() {
    override val series = true
}
