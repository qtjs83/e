package fr.stopsnap

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

/**
 * Surveille Snapchat et fait "Retour" dès que tu arrives sur :
 *  - l'onglet Spotlight
 *  - une Story publique (créateurs, médias, inconnus : ils ont un bouton "S'abonner")
 * Les Stories de tes amis n'ont pas de bouton "S'abonner", elles restent visibles.
 *
 * Snapchat change souvent son interface : si un jour ça ne bloque plus,
 * ajuste les listes de mots ci-dessous.
 */
class SnapGuardService : AccessibilityService() {

    // Nom de l'onglet Spotlight (identique en français et en anglais)
    private val spotlightWords = listOf("spotlight")

    // Boutons qui n'apparaissent que sur du contenu public (pas sur tes amis)
    private val publicMarkers = listOf("s'abonner", "s’abonner", "subscribe")

    private var lastCheck = 0L
    private var lastBlock = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.packageName != SNAPCHAT) return
        val now = System.currentTimeMillis()
        if (now - lastCheck < 250 || now - lastBlock < 900) return
        lastCheck = now

        val root = rootInActiveWindow ?: return
        if (root.packageName != SNAPCHAT) return

        if (isSpotlightOpen(root) || isPublicContentOpen(root)) {
            lastBlock = now
            performGlobalAction(GLOBAL_ACTION_BACK)
            Toast.makeText(this, "Bloqué par StopSnap", Toast.LENGTH_SHORT).show()
        }
    }

    /** L'onglet Spotlight de la barre du bas est sélectionné. */
    private fun isSpotlightOpen(root: AccessibilityNodeInfo): Boolean =
        anyNode(root) { n ->
            matches(n, spotlightWords) && (n.isSelected || n.parent?.isSelected == true)
        }

    /** Un bouton "S'abonner" est visible = contenu d'un inconnu. */
    private fun isPublicContentOpen(root: AccessibilityNodeInfo): Boolean =
        anyNode(root) { n -> n.isVisibleToUser && matches(n, publicMarkers) }

    private fun matches(n: AccessibilityNodeInfo, words: List<String>): Boolean {
        val label = ((n.text ?: "").toString() + " " + (n.contentDescription ?: "")).lowercase().trim()
        if (label.isEmpty()) return false
        return words.any { label == it || label.startsWith("$it ") || label.endsWith(" $it") }
    }

    private fun anyNode(node: AccessibilityNodeInfo, depth: Int = 0, test: (AccessibilityNodeInfo) -> Boolean): Boolean {
        if (depth > 40) return false
        if (test(node)) return true
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            if (anyNode(child, depth + 1, test)) return true
        }
        return false
    }

    override fun onInterrupt() {}

    companion object {
        const val SNAPCHAT = "com.snapchat.android"
    }
}
