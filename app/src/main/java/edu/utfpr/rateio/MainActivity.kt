package edu.utfpr.rateio

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import edu.utfpr.rateio.database.DatabaseHandler
import edu.utfpr.rateio.databinding.ActivityMainBinding

// tela do menu
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // soma do que foi lancado (fica so na memoria, fechou o app zera)
    private var total = 0.0

    // abre outra tela e ESPERA a resposta dela
    // tem que ficar aqui fora (registrar na criacao da tela), dentro do clique da erro
    private val launcher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        // esse bloco so roda quando a outra tela da finish()
        val dados = result.data
        // RESULT_OK = a outra tela chamou setResult. se apertou voltar vem CANCELED e ignora
        if (result.resultCode == RESULT_OK && dados != null) {
            val valor = dados.getDoubleExtra("valor", 0.0) // mesma chave do putExtra la
            total += valor
            binding.tvTotal.text = String.format("Total: R$ %.2f", total)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)

        enableEdgeToEdge()
        setContentView(binding.root) // binding.root e nao R.layout, senao os cliques nao funcionam
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setButtonListeners()
    }

    override fun onStart() {
        super.onStart()

        val banco = DatabaseHandler(this)
        var soma = 0.0
        for (despesa in banco.listarDespesas()) {
            soma += despesa.valor
        }
        total = soma
        binding.tvTotal.text = String.format("Total: R$ %.2f", total)
    }

    private fun setButtonListeners() {
        binding.btCadastrarPessoa.setOnClickListener {
            val intent = Intent(this, CadastrarPessoaActivity::class.java)
            startActivity(intent) // so abre, nao espera resposta
        }
        binding.btLancarDespesa.setOnClickListener {
            val intent = Intent(this, LancarDespesaActivity::class.java)
            launcher.launch(intent) // abre esperando o valor de volta
        }
        binding.btRatear.setOnClickListener {
            val intent = Intent(this, RatearActivity::class.java)
            startActivity(intent)
        }
        binding.btGerenciarPessoas.setOnClickListener {
            val intent = Intent(this, ListarPessoasActivity::class.java)
            startActivity(intent)
        }
    }
}
