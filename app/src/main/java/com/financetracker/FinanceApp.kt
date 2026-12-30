package com.financetracker

import android.app.Application
import com.financetracker.data.FinanceRepository
import com.financetracker.data.db.AppDatabase

class FinanceApp : Application() {
    val repository by lazy { FinanceRepository(AppDatabase.open(this), System::currentTimeMillis) }
}
