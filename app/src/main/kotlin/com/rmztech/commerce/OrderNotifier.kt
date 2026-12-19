package com.rmztech.commerce

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.rmztech.commerce.domain.Receipt

object OrderNotifier {
    fun show(context: Context, receipt: Receipt, arabic: Boolean) {
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) return
        val manager = context.getSystemService(NotificationManager::class.java)
        val channel = "demo_orders"
        manager.createNotificationChannel(NotificationChannel(channel,
            if (arabic) "الطلبات التجريبية" else "Demo orders", NotificationManager.IMPORTANCE_DEFAULT))
        val open = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val notice = Notification.Builder(context, channel)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(if (arabic) "تم تأكيد طلبك التجريبي" else "Demo order confirmed")
            .setContentText(if (arabic) "لم يتم خصم أي مبلغ" else "No payment was taken")
            .setContentIntent(open).setAutoCancel(true).build()
        manager.notify(receipt.number.hashCode(), notice)
    }
}
