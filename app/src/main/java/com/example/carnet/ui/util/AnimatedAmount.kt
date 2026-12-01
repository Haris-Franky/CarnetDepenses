package com.example.carnet.ui.util

import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.animateValueAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue

private val LongToVector = TwoWayConverter<Long, AnimationVector1D>(
    convertToVector = { AnimationVector1D(it.toFloat()) },
    convertFromVector = { it.value.toLong() }
)

/**
 * Renvoie le montant à afficher : il glisse en 700 ms vers la nouvelle valeur.
 * Au démarrage à froid, l'état initial vaut 0 puis Room émet les vrais totaux :
 * le montant « compte » donc de 0 jusqu'à sa valeur. Après une rotation, la valeur
 * est déjà connue : aucune animation n'est rejouée.
 */
@Composable
fun animatedAmount(target: Long): Long {
    val value by animateValueAsState(
        targetValue = target,
        typeConverter = LongToVector,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "amount"
    )
    // Une fois l'animation terminée, on affiche la valeur exacte (pas l'arrondi du Float).
    return if (value == target.toFloat().toLong()) target else value
}
