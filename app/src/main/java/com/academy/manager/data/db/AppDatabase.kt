package com.academy.manager.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.academy.manager.data.dao.AdjustmentDao
import com.academy.manager.data.dao.AttendanceDao
import com.academy.manager.data.dao.AuditLogDao
import com.academy.manager.data.dao.ChargeDao
import com.academy.manager.data.dao.FeePlanDao
import com.academy.manager.data.dao.FeeTemplateDao
import com.academy.manager.data.dao.InstalmentDao
import com.academy.manager.data.dao.PaymentAllocationDao
import com.academy.manager.data.dao.PaymentDao
import com.academy.manager.data.dao.PromiseToPayDao
import com.academy.manager.data.dao.RefundDao
import com.academy.manager.data.dao.ReversalDao
import com.academy.manager.data.dao.StudentDao
import com.academy.manager.data.dao.StudentServiceDao
import com.academy.manager.data.dao.UserDao
import com.academy.manager.data.entity.Adjustment
import com.academy.manager.data.entity.AttendanceRecord
import com.academy.manager.data.entity.AuditLog
import com.academy.manager.data.entity.Charge
import com.academy.manager.data.entity.FeePlan
import com.academy.manager.data.entity.FeeTemplate
import com.academy.manager.data.entity.Instalment
import com.academy.manager.data.entity.Payment
import com.academy.manager.data.entity.PaymentAllocation
import com.academy.manager.data.entity.PromiseToPay
import com.academy.manager.data.entity.Refund
import com.academy.manager.data.entity.Reversal
import com.academy.manager.data.entity.Student
import com.academy.manager.data.entity.StudentService
import com.academy.manager.data.entity.User
import com.academy.manager.data.seed.DemoDataSeeder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        User::class, Student::class, FeeTemplate::class, FeePlan::class, Instalment::class,
        Charge::class, Payment::class, PaymentAllocation::class, Adjustment::class, Refund::class,
        Reversal::class, PromiseToPay::class, AttendanceRecord::class, StudentService::class,
        AuditLog::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun studentDao(): StudentDao
    abstract fun feeTemplateDao(): FeeTemplateDao
    abstract fun feePlanDao(): FeePlanDao
    abstract fun instalmentDao(): InstalmentDao
    abstract fun chargeDao(): ChargeDao
    abstract fun paymentDao(): PaymentDao
    abstract fun paymentAllocationDao(): PaymentAllocationDao
    abstract fun adjustmentDao(): AdjustmentDao
    abstract fun refundDao(): RefundDao
    abstract fun reversalDao(): ReversalDao
    abstract fun promiseToPayDao(): PromiseToPayDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun studentServiceDao(): StudentServiceDao
    abstract fun auditLogDao(): AuditLogDao

    companion object {
        const val DATABASE_NAME = "academy_manager.db"

        @Volatile
        private var instance: AppDatabase? = null

        /** [applicationScope] is used only to launch the one-time demo-data seeding coroutine
         *  from inside [RoomDatabase.Callback.onCreate], which itself cannot suspend. */
        fun getInstance(context: Context, applicationScope: CoroutineScope): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context.applicationContext, applicationScope).also { instance = it }
            }
        }

        private fun buildDatabase(context: Context, applicationScope: CoroutineScope): AppDatabase {
            return Room.databaseBuilder(context, AppDatabase::class.java, DATABASE_NAME)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        applicationScope.launch(Dispatchers.IO) {
                            val database = instance
                            if (database != null) {
                                DemoDataSeeder(database).seed()
                            }
                        }
                    }
                })
                .build()
        }
    }
}
