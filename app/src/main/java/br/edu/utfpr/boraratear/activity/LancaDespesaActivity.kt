package br.edu.utfpr.boraratear.activity

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import br.edu.utfpr.boraratear.R
import br.edu.utfpr.model.boraratear.BancoDadosHelper

class LancaDespesaActivity : AppCompatActivity() {

    private lateinit var edtValor: EditText
    private lateinit var chkDespesaCompartilhada: CheckBox
    private lateinit var spnQuemPaga: Spinner
    private lateinit var txtQuemPaga: TextView
    private lateinit var btnAdicionarDespesa: Button

    private lateinit var bancoDados: BancoDadosHelper

    private var pessoas: List<String> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_lanca_despesa)

        edtValor = findViewById(R.id.edtValor)
        chkDespesaCompartilhada =
            findViewById(R.id.chkDespesaCompartilhada)
        spnQuemPaga = findViewById(R.id.spnQuemPaga)
        txtQuemPaga = findViewById(R.id.txtQuemPaga)
        btnAdicionarDespesa =
            findViewById(R.id.btnAdicionarDespesa)

        bancoDados = BancoDadosHelper(this)

        carregarPessoas()

        chkDespesaCompartilhada.setOnCheckedChangeListener { _, marcado ->

            spnQuemPaga.isEnabled = !marcado
            txtQuemPaga.isEnabled = !marcado
        }

        btnAdicionarDespesa.setOnClickListener {

            adicionarDespesa()
        }
    }

    private fun carregarPessoas() {

        pessoas = bancoDados.buscarPessoasParaRatear()

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            pessoas
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spnQuemPaga.adapter = adapter
    }

    private fun adicionarDespesa() {

        val valorTexto = edtValor.text.toString()
            .trim()
            .replace(",", ".")

        val valor = valorTexto.toDoubleOrNull()

        if (valor == null || valor <= 0) {

            Toast.makeText(
                this,
                "Informe um valor válido!",
                Toast.LENGTH_SHORT
            ).show()

            edtValor.requestFocus()
            return
        }

        val compartilhada = chkDespesaCompartilhada.isChecked

        val pessoaPagadora = if (!compartilhada) {

            if (pessoas.isEmpty()) {

                Toast.makeText(
                    this,
                    "Cadastre uma pessoa antes de lançar a despesa!",
                    Toast.LENGTH_SHORT
                ).show()

                return
            }

            spnQuemPaga.selectedItem.toString()

        } else {
            null
        }

        val sucesso = bancoDados.adicionarDespesa(
            valor,
            compartilhada,
            pessoaPagadora
        )

        if (sucesso) {

            Toast.makeText(
                this,
                "Despesa adicionada com sucesso!",
                Toast.LENGTH_SHORT
            ).show()

            edtValor.text.clear()
            chkDespesaCompartilhada.isChecked = false

        } else {

            Toast.makeText(
                this,
                "Erro ao adicionar despesa!",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        bancoDados.close()
    }
}