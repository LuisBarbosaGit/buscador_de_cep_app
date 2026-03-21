package com.example.trabalhojava

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
// --- NOVOS IMPORTS PARA A IMAGEM ---
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.ColorFilter
// ------------------------------------
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.trabalhojava.ui.theme.TrabalhoJavaTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TrabalhoJavaTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CepScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

class CepViewModel : ViewModel() {
    var endereco by mutableStateOf<Endereco?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun buscarCep(cep: String) {
        val cepLimpo = cep.replace("-", "").trim()

        if (cepLimpo.length != 8) {
            errorMessage = "CEP inválido. Digite 8 números."
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val result = RetrofitClient.api.buscarCep(cepLimpo)
                if (result.erro == "true") {
                    errorMessage = "CEP não encontrado."
                    endereco = null
                } else {
                    endereco = result
                }
            } catch (e: Exception) {
                errorMessage = "Erro ao buscar CEP: Verifique sua conexão."
                endereco = null
            } finally {
                isLoading = false
            }
        }
    }
}

@Composable
fun CepScreen(modifier: Modifier = Modifier, viewModel: CepViewModel = viewModel()) {
    var cepInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.Top
    ) {

        Spacer(modifier = Modifier.height(64.dp))


        Image(

            painter = painterResource(id = R.drawable.ic_localizacao),
            contentDescription = "Ícone de localização",
            modifier = Modifier
                .size(100.dp)
                .padding(bottom = 16.dp),
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
        )

        Text(
            text = "Buscador de CEP",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        OutlinedTextField(
            value = cepInput,
            onValueChange = { novoValor ->
                if (novoValor.length <= 8 && novoValor.all { it.isDigit() }) {
                    cepInput = novoValor
                }
            },
            label = { Text("Digite o CEP") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { viewModel.buscarCep(cepInput) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !viewModel.isLoading
        ) {
            if (viewModel.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Buscar Endereço")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        viewModel.errorMessage?.let { erro ->
            Text(text = erro, color = MaterialTheme.colorScheme.error)
        }

        viewModel.endereco?.let { end ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Rua: ${end.logradouro}", style = MaterialTheme.typography.bodyLarge)
                    Text(text = "Bairro: ${end.bairro}", style = MaterialTheme.typography.bodyLarge)
                    Text(text = "Cidade: ${end.localidade} - ${end.uf}", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}