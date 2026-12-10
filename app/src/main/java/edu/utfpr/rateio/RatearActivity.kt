package edu.utfpr.rateio

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import edu.utfpr.rateio.adapter.RateioAdapter
import edu.utfpr.rateio.database.DatabaseHandler
import edu.utfpr.rateio.databinding.ActivityRatearBinding
import edu.utfpr.rateio.entity.Rateio

// tela do resultado: lista com quanto cada um paga
class RatearActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRatearBinding
    private lateinit var banco: DatabaseHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRatearBinding.inflate(layoutInflater)

        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = DatabaseHandler(this)

        // calcula -> joga no adapter -> liga o adapter na listview
        val resultado = calcularRateio()

        val adapter = RateioAdapter(this, resultado)
        binding.lvRateio.adapter = adapter

        binding.btVoltar.setOnClickListener {
            finish()
        }

    }

    // ex prova: 45 + 15 compartilhado / 3 = 20 cada, jose + 10 da bebida = 30
    private fun calcularRateio(): MutableList<Rateio> {
        val pessoas = banco.listarPessoasParaRatear()
        val despesas = banco.listarDespesas()

        val resultado = mutableListOf<Rateio>()

        // sem pessoa ia dividir por zero
        if (pessoas.isEmpty()) {
            return resultado
        }
        // soma so as compartilhadas (0.0 pra ser Double, 0 vira Int)
        var totalCompartilhado = 0.0
        for (despesa in despesas) {
            if (despesa.compartilhada) {
                totalCompartilhado += despesa.valor
            }
        }

        val valorPorPessoa = totalCompartilhado / pessoas.size
        // pra cada pessoa: parte dividida + o que e so dela
        for (pessoa in pessoas) {
            var individual = 0.0
            for (despesa in despesas) {
                if (!despesa.compartilhada && despesa.quemPaga == pessoa.nome) {
                    individual += despesa.valor
                }
            }
            resultado.add(Rateio(pessoa.nome, valorPorPessoa + individual))
        }

        return resultado
    }
}
