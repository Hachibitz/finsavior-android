package br.com.finsavior.data.repository

import br.com.finsavior.core.network.FinSaviorApi
import java.lang.reflect.Proxy

/**
 * Proxy dinâmico simples para instanciar FinSaviorApi em testes unitários sem mocks externos.
 */
val FakeFinSaviorApi: FinSaviorApi = Proxy.newProxyInstance(
    FinSaviorApi::class.java.classLoader,
    arrayOf(FinSaviorApi::class.java)
) { _, method, _ ->
    error("Unexpected call to ${method.name}")
} as FinSaviorApi
