package br.edu.utfpr.boraratear.activity

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import br.edu.utfpr.boraratear.R
import br.edu.utfpr.model.boraratear.BancoDadosHelper
import java.text.NumberFormat
import java.util.Locale

class RatearContaActivity : AppCompatActivity() {

    private lateinit var layoutRateio: LinearLayout
    private lateinit var bancoDados: BancoDadosHelper

    private val formatoMoeda = NumberFormat.getCurrencyInstance(
        Locale("pt", "BR")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_rateio)

        layoutRateio = findViewById(R.id.layoutRateio)

        bancoDados = BancoDadosHelper(this)

        calcularRateio()
    }

    private fun calcularRateio() {

        val pessoas = bancoDados.buscarPessoasParaRatear()
        val despesas = bancoDados.buscarDespesas()

        layoutRateio.removeAllViews()

        if (pessoas.isEmpty()) {

            Toast.makeText(
                this,
                "Nenhuma pessoa cadastrada para o rateio!",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        val valoresIndividuais = pessoas.associateWith {
            0L
        }.toMutableMap()

        var totalCompartilhado = 0L

        for (despesa in despesas) {

            val valorCentavos = Math.round(despesa.valor * 100)

            if (despesa.compartilhada) {

                totalCompartilhado += valorCentavos

            } else {

                val pessoa = despesa.pessoaPagadora

                if (pessoa != null && valoresIndividuais.containsKey(pessoa)) {

                    valoresIndividuais[pessoa] =
                        valoresIndividuais[pessoa]!! + valorCentavos
                }
            }
        }

        val quantidadePessoas = pessoas.size

        val valorBase = totalCompartilhado / quantidadePessoas
        val resto = totalCompartilhado % quantidadePessoas

        pessoas.forEachIndexed { index, pessoa ->

            val valorCompartilhado = valorBase +
                    if (index < resto.toInt()) 1 else 0

            valoresIndividuais[pessoa] =
                valoresIndividuais[pessoa]!! + valorCompartilhado
        }

        pessoas.forEach { pessoa ->

            val valorTotal = valoresIndividuais[pessoa] ?: 0L

            adicionarPessoaNaLista(
                pessoa,
                valorTotal
            )
        }
    }

    private fun adicionarPessoaNaLista(
        nome: String,
        valorCentavos: Long
    ) {

        val textView = TextView(this)

        textView.text = "$nome - ${formatoMoeda.format(valorCentavos / 100.0)}"

        textView.textSize = 18f

        textView.gravity = Gravity.CENTER_VERTICAL

        textView.setPadding(12, 0, 12, 0)

        textView.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            42.dp()
        )

        layoutRateio.addView(textView)

        val divisor = View(this)

        divisor.setBackgroundColor(
            android.graphics.Color.GRAY
        )

        divisor.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            1.dp()
        )

        layoutRateio.addView(divisor)
    }

    private fun Int.dp(): Int {
        return (this * resources.displayMetrics.density).toInt()
    }

    override fun onDestroy() {
        super.onDestroy()
        bancoDados.close()
    }
}