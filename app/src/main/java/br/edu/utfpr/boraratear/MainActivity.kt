package br.edu.utfpr.boraratear

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.edu.utfpr.boraratear.activity.CadastrarPessoaActivity
import br.edu.utfpr.boraratear.activity.LancaDespesaActivity
import br.edu.utfpr.boraratear.activity.RatearContaActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val btnLancarDespesas = findViewById<Button>(R.id.btnLancarDespesas)
        val btnRatearConta = findViewById<Button>(R.id.btnRatearConta)
        val btnCadastroPessoas = findViewById<Button>(R.id.btnCadastroPessoas)
        btnCadastroPessoas.setOnClickListener {
            val intent = Intent(this, CadastrarPessoaActivity::class.java)
            startActivity(intent)
        }

        btnLancarDespesas.setOnClickListener {

            val intent = Intent(this, LancaDespesaActivity::class.java)

            startActivity(intent)
        }

        btnRatearConta.setOnClickListener {

            val intent = Intent(this, RatearContaActivity::class.java)

            startActivity(intent)
        }
    }


}