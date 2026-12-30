package com.atlasfit.app

import android.app.Application
import com.atlasfit.app.data.local.AtlasfitDatabase
import com.atlasfit.app.data.repository.AtlasfitRepository

class AtlasfitApplication : Application() {
    val database by lazy { AtlasfitDatabase.create(this) }
    val repository by lazy { AtlasfitRepository(database) }
}
