package br.univali.caminhocerto.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun App(vm: JogoViewModel = viewModel()) {
    val nav = rememberNavController()
    val estado by vm.estado.collectAsStateWithLifecycle()

    val papel = lightColorScheme(
        primary = Cores.Porta, onPrimary = Cores.CartaA,
        surface = Cores.CartaA, onSurface = Cores.Texto,
        surfaceContainerHigh = Cores.Fundo, outline = Cores.Corredor
    )
    MaterialTheme(colorScheme = papel) {
        NavHost(navController = nav, startDestination = "menu") {
            composable("menu") {
                MenuScreen(
                    estado = estado,
                    onAbrir = { id ->
                        vm.abrir(id)
                        nav.navigate("jogo") { launchSingleTop = true }
                    },
                    onZerar = vm::zerarProgresso
                )
            }
            composable("jogo") {
                JogoScreen(
                    estado = estado,
                    onAndar = vm::andar,
                    onDesfazer = vm::desfazer,
                    onRecomecar = vm::recomecar,
                    onDica = vm::pedirDica,
                    onProximo = { id -> vm.abrir(id) },
                    onSair = {
                        // Durante a transição, a tela de jogo ainda pode receber eventos.
                        if (nav.currentDestination?.route == "jogo") {
                            nav.popBackStack("menu", inclusive = false)
                            vm.sair()
                        }
                    }
                )
            }
        }
    }
}
