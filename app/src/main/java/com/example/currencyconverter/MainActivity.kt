package com.example.currencyconverter

import android.graphics.Paint
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.currencyconverter.databinding.ActivityMainBinding
import java.util.Locale

/**
 * Écran unique du convertisseur de devises.
 * La saisie se fait uniquement avec le clavier numérique de l'application.
 */
class MainActivity : AppCompatActivity() {

    // View Binding : accès typé à toutes les vues de activity_main.xml
    private lateinit var binding: ActivityMainBinding

    // Taux fixes exprimés pour 1 EUR (l'euro sert de devise pivot)
    private val taux = mapOf(
        "EUR" to 1.0, "USD" to 1.17, "TND" to 3.40,
        "GBP" to 0.87, "JPY" to 172.50, "CAD" to 1.62
    )

    // Nombre maximal de caractères du montant
    private val longueurMaxMontant = 10

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Montant et résultat soulignés
        binding.tvMontant.paintFlags = binding.tvMontant.paintFlags or Paint.UNDERLINE_TEXT_FLAG
        binding.tvResultat.paintFlags = binding.tvResultat.paintFlags or Paint.UNDERLINE_TEXT_FLAG

        configurerSpinners()
        configurerClavier()

        binding.btnConvertir.setOnClickListener { lancerConversion() }
        binding.btnInverser.setOnClickListener { inverserDevises() }
    }

    /** Remplit les deux Spinner depuis R.array.devises (USD en source, EUR en cible). */
    private fun configurerSpinners() {
        val adapter = ArrayAdapter.createFromResource(
            this, R.array.devises, R.layout.spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        binding.spDeviseSource.adapter = adapter
        binding.spDeviseCible.adapter = adapter

        val devises = resources.getStringArray(R.array.devises).toList()
        binding.spDeviseSource.setSelection(devises.indexOf("USD"))
        binding.spDeviseCible.setSelection(devises.indexOf("EUR"))
    }

    /** Associe chaque touche du clavier à son action. */
    private fun configurerClavier() {
        val touchesSaisie: List<Button> = listOf(
            binding.btn0, binding.btn1, binding.btn2, binding.btn3, binding.btn4,
            binding.btn5, binding.btn6, binding.btn7, binding.btn8, binding.btn9,
            binding.btnPoint
        )
        for (touche in touchesSaisie) {
            touche.setOnClickListener { ajouterCaractere(touche.text.toString()) }
        }
        binding.btnClear.setOnClickListener { reinitialiser() }
    }

    /** Ajoute un chiffre ou un point à la fin du montant en respectant les règles de gestion. */
    private fun ajouterCaractere(c: String) {
        val montantActuel = binding.tvMontant.text.toString()
        val montantInitial = getString(R.string.montant_initial)

        // Limite de 10 caractères
        if (montantActuel.length >= longueurMaxMontant) return

        val nouveauMontant = if (c == ".") {
            // Un seul point décimal autorisé
            if (montantActuel.contains(".")) return
            montantActuel + c
        } else if (montantActuel == montantInitial) {
            // Le premier chiffre tapé remplace le « 0 » initial
            c
        } else {
            montantActuel + c
        }
        binding.tvMontant.text = nouveauMontant
    }

    /** Touche « C » : montant remis à 0 et résultat vidé. */
    private fun reinitialiser() {
        binding.tvMontant.text = getString(R.string.montant_initial)
        binding.tvResultat.text = ""
    }

    /** Lit le montant et les devises choisies, puis affiche le résultat arrondi à 2 décimales. */
    private fun lancerConversion() {
        val montant = binding.tvMontant.text.toString().toDoubleOrNull() ?: 0.0

        // Montant nul : message d'erreur
        if (montant == 0.0) {
            Toast.makeText(this, R.string.toast_montant_vide, Toast.LENGTH_SHORT).show()
            return
        }

        val source = binding.spDeviseSource.selectedItem.toString()
        val cible = binding.spDeviseCible.selectedItem.toString()

        // Même devise : le résultat égale le montant (pas d'erreur)
        val resultat = if (source == cible) montant else convertir(montant, source, cible)
        binding.tvResultat.text = String.format(Locale.US, "%.2f", resultat)
    }

    /** Convertit en passant par l'euro : montant / taux(source) * taux(cible). */
    private fun convertir(montant: Double, source: String, cible: String): Double {
        val montantEnEuro = montant / taux.getValue(source)
        return montantEnEuro * taux.getValue(cible)
    }

    /** Échange les deux devises, puis relance la conversion si un résultat est affiché. */
    private fun inverserDevises() {
        val positionSource = binding.spDeviseSource.selectedItemPosition
        val positionCible = binding.spDeviseCible.selectedItemPosition
        binding.spDeviseSource.setSelection(positionCible)
        binding.spDeviseCible.setSelection(positionSource)

        if (binding.tvResultat.text.isNotEmpty()) {
            lancerConversion()
        }
    }
}
