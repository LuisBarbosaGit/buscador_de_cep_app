package com.example.trabalhojava

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.trabalhojava.ui.theme.TrabalhoJavaTheme
import kotlinx.coroutines.launch
import retrofit2.HttpException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TrabalhoJavaTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CnpjScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

class CnpjViewModel : ViewModel() {
    var empresaData by mutableStateOf<CnpjResponse?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun buscarCnpj(cnpj: String) {
        val cnpjLimpo = cnpj.replace(Regex("[^0-9]"), "").trim()

        if (cnpjLimpo.length != 14) {
            errorMessage = "CNPJ inválido. Digite 14 números."
            empresaData = null
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val result = RetrofitClient.api.buscarCnpj(cnpjLimpo)
                empresaData = result
            } catch (e: HttpException) {
                if (e.code() == 404) {
                    errorMessage = "CNPJ não encontrado na Receita Federal."
                } else if (e.code() == 401) {
                    errorMessage = "Erro de autorização. Verifique seu token."
                } else {
                    errorMessage = "Erro na API: ${e.message()}"
                }
                empresaData = null
            } catch (e: Exception) {
                errorMessage = "Erro de conexão. Verifique sua internet."
                empresaData = null
            } finally {
                isLoading = false
            }
        }
    }
}

@Composable
fun CnpjScreen(modifier: Modifier = Modifier, viewModel: CnpjViewModel = viewModel()) {
    var cnpjInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Image(
            painter = painterResource(id = R.drawable.ic_localizacao),
            contentDescription = "Ícone do App",
            modifier = Modifier
                .size(80.dp)
                .padding(bottom = 16.dp),
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
        )

        Text(
            text = "Consulta de CNPJ",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        OutlinedTextField(
            value = cnpjInput,
            onValueChange = { novoValor ->
                if (novoValor.length <= 14 && novoValor.all { it.isDigit() }) {
                    cnpjInput = novoValor
                }
            },
            label = { Text("Digite o CNPJ (só números)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { viewModel.buscarCnpj(cnpjInput) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !viewModel.isLoading
        ) {
            if (viewModel.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Buscar Empresa")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        viewModel.errorMessage?.let { erro ->
            Text(text = erro, color = MaterialTheme.colorScheme.error)
        }

        viewModel.empresaData?.let { empresa ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Razão Social:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(text = empresa.razao_social, modifier = Modifier.padding(bottom = 8.dp))

                    if (!empresa.nome_fantasia.isNullOrEmpty()) {
                        Text(text = "Nome Fantasia:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(text = empresa.nome_fantasia, modifier = Modifier.padding(bottom = 8.dp))
                    }

                    Text(text = "Situação:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(text = empresa.situacao?.nome ?: "Desconhecida", modifier = Modifier.padding(bottom = 8.dp))

                    Text(text = "Tipo:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(text = empresa.tipo, modifier = Modifier.padding(bottom = 8.dp))
                }
            }
        }
    }
}