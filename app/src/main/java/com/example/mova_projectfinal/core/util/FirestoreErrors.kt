package com.example.mova_projectfinal.core.util

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FirebaseFirestoreException

fun Exception.toFirestoreUserMessage(): String = when {
    this is FirebaseNetworkException -> "No internet connection"
    this is FirebaseFirestoreException &&
            code == FirebaseFirestoreException.Code.PERMISSION_DENIED ->
        "Permission denied. Check your Firestore rules"
    this is FirebaseFirestoreException &&
            code == FirebaseFirestoreException.Code.UNAVAILABLE -> "No internet connection"
    else -> "Something went wrong. Please try again"
}