package com.example.modulo_solicitudes.util

import android.R
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.example.modulo_solicitudes.MainActivity

object LocalNotificationHelper {
    private const val CHANNEL_ID = "solicitudes_channel_id"
    private const val CHANNEL_NAME = "Avisos de Solicitudes"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notificaciones locales para cambios de estado y asignación de solicitudes"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    @SuppressLint("MissingPermission")
    fun sendNotification(context: Context, title: String, message: String, notificationId: Int = System.currentTimeMillis().toInt()) {
        createNotificationChannel(context)

        Toast.makeText(context, "$title\n$message", Toast.LENGTH_LONG).show()

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        try {
            manager.notify(notificationId, builder.build())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // 1. Nueva solicitud recibida.
    fun notifyNuevaSolicitud(context: Context, codigo: String, titulo: String) {
        sendNotification(
            context = context,
            title = "🔔 Nueva solicitud recibida ($codigo)",
            message = "Se ha registrado la solicitud \"$titulo\". Estado: Recibida."
        )
    }

    // 2. Solicitud asignada al técnico.
    fun notifySolicitudAsignada(context: Context, codigo: String, tecnico: String) {
        sendNotification(
            context = context,
            title = "👷 Solicitud asignada ($codigo)",
            message = "Asignada a: $tecnico. Estado: Asignada."
        )
    }

    // 3. Actualización de estado.
    fun notifyActualizacionEstado(context: Context, codigo: String, nuevoEstado: String) {
        sendNotification(
            context = context,
            title = "🔄 Actualización de estado ($codigo)",
            message = "La solicitud $codigo ha cambiado a estado: $nuevoEstado."
        )
    }

    // 4. Solicitud resuelta (pendiente de confirmación del cliente).
    fun notifySolicitudResuelta(context: Context, codigo: String) {
        sendNotification(
            context = context,
            title = "✅ Solicitud resuelta ($codigo)",
            message = "Propuesta de resolución registrada. Pendiente de confirmación del cliente."
        )
    }
}
