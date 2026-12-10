package edu.utfpr.rateio

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import edu.utfpr.rateio.adapter.PessoaAdapter
import edu.utfpr.rateio.database.DatabaseHandler
import edu.utfpr.rateio.databinding.ActivityListarPessoasBinding

// lista de pessoas com botao de editar (igual ListarActivity do prof)
class ListarPessoasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListarPessoasBinding
    private lateinit var banco: DatabaseHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityListarPessoasBinding.inflate(layoutInflater)

        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = DatabaseHandler(this)

        // abre sem putExtra -> tela de edicao vazia -> salvar faz insert
        binding.btNova.setOnClickListener {
            val intent = Intent(this, EditarPessoaActivity::class.java)
            startActivity(intent)
        }

        binding.btVoltar.setOnClickListener {
            finish()
        }

    }

    // onStart e nao onCreate: roda toda vez que a tela volta a aparecer
    // (editou e deu finish la -> volta aqui -> recarrega do banco atualizado)
    override fun onStart() {
        super.onStart()

        val registros = banco.listarPessoasParaRatear()
        val adapter = PessoaAdapter(this, registros)
        binding.lvPessoas.adapter = adapter
    }
}
