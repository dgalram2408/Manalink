package com.manalink.app.repositorios

import com.google.firebase.auth.FirebaseAuth

class AuthRepository {

    private val firebaseAuth = FirebaseAuth.getInstance()
    fun registrarUsuario(
        email: String,
        password: String,
        onResultado: (Boolean, String?) -> Unit
    ) {
        firebaseAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { tarea ->
                if (tarea.isSuccessful) {
                    onResultado(true, null)
                } else {
                    onResultado(false, tarea.exception?.message)
                }
            }
    }
    fun iniciarSesion(
        email: String,
        password: String,
        onResultado: (Boolean, String?) -> Unit
    ) {
        firebaseAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { tarea ->
                if (tarea.isSuccessful) {
                    onResultado(true, null)
                } else {
                    onResultado(false, tarea.exception?.message)
                }
            }
    }
    fun cerrarSesion() {
        firebaseAuth.signOut()
    }
    fun recuperarPassword(
        email: String,
        onResultado: (Boolean, String?) -> Unit
    ) {
        firebaseAuth.sendPasswordResetEmail(email)
            .addOnCompleteListener { tarea ->
                if (tarea.isSuccessful) {
                    onResultado(true, null)
                } else {
                    onResultado(false, tarea.exception?.message)
                }
            }
    }
    fun obtenerUsuarioActual() = firebaseAuth.currentUser

    fun escucharEstadoSesion(
        onCambio: (Boolean) -> Unit
    ): FirebaseAuth.AuthStateListener {

        val listener = FirebaseAuth.AuthStateListener { auth ->
            onCambio(auth.currentUser != null)
        }

        firebaseAuth.addAuthStateListener(listener)

        return listener
    }

    fun dejarDeEscucharSesion(listener: FirebaseAuth.AuthStateListener) {
        firebaseAuth.removeAuthStateListener(listener)
    }
}