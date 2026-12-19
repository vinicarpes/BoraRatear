package br.edu.utfpr.boraratear.activity

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import br.edu.utfpr.boraratear.R
import br.edu.utfpr.boraratear.model.BancoDadosHelper

class CadastrarPessoaActivity : AppCompatActivity() {

    private lateinit var edtNome: AutoCompleteTextView
    private lateinit var btnCadastrar: Button
    private lateinit var bancoDados: BancoDadosHelper

    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_cadastrar_pessoa)

        edtNome = findViewById(R.id.edtNome)
        btnCadastrar = findViewById(R.id.btnCadastrar)

        bancoDados = BancoDadosHelper(this)

        adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            mutableListOf()
        )

        edtNome.setAdapter(adapter)

        edtNome.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
            }

            override fun afterTextChanged(s: Editable?) {

                val nome = s.toString().trim()

                adapter.clear()

                if (nome.isNotEmpty()) {

                    val pessoas = bancoDados.buscarPessoas(nome)

                    adapter.addAll(pessoas)
                    adapter.notifyDataSetChanged()

                    if (pessoas.isNotEmpty()) {
                        edtNome.showDropDown()
                    }
                }
            }
        })

        btnCadastrar.setOnClickListener {

            val nome = edtNome.text.toString().trim()

            if (nome.isEmpty()) {

                Toast.makeText(
                    this,
                    "Informe o nome da pessoa!",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                val cadastrado = bancoDados.cadastrarPessoa(nome)

                if (cadastrado) {

                    Toast.makeText(
                        this,
                        "Pessoa cadastrada com sucesso!",
                        Toast.LENGTH_SHORT
                    ).show()

                    edtNome.text.clear()

                } else {

                    Toast.makeText(
                        this,
                        "Essa pessoa já participa do rateio!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        bancoDados.close()
    }
}