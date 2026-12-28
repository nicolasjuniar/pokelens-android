package juniar.nicolas.pokelens.feature.auth

import app.cash.turbine.test
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import juniar.nicolas.pokelens.core.domain.auth.AuthError
import juniar.nicolas.pokelens.core.domain.auth.AuthFailure
import juniar.nicolas.pokelens.core.domain.repository.AuthRepository
import juniar.nicolas.pokelens.core.domain.usecase.LoginUseCase
import juniar.nicolas.pokelens.core.domain.usecase.LogoutUseCase
import juniar.nicolas.pokelens.core.domain.usecase.RegisterUseCase
import juniar.nicolas.pokelens.core.testing.FakeAuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

class AuthViewModelTest : StringSpec({
    val dispatcher = UnconfinedTestDispatcher()
    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec { Dispatchers.resetMain() }

    fun repository(): AuthRepository = FakeAuthRepository()

    "splash routes to login when no session" {
        val viewModel = SplashViewModel(repository())
        viewModel.checkSession()

        viewModel.uiEffect.test {
            awaitItem() shouldBe SplashUiEffect.NavigateLogin
            cancelAndIgnoreRemainingEvents()
        }
    }

    "splash routes to home when session exists" {
        val repository = repository()
        kotlinx.coroutines.runBlocking { repository.register("Nicolas", "juniar", "secret123") }
        val viewModel = SplashViewModel(repository)
        viewModel.checkSession()

        viewModel.uiEffect.test {
            awaitItem() shouldBe SplashUiEffect.NavigateHome
            cancelAndIgnoreRemainingEvents()
        }
    }

    "login validates and navigates home on success" {
        val repository = repository()
        kotlinx.coroutines.runBlocking { repository.register("Nicolas", "juniar", "secret123") }
        val viewModel = LoginViewModel(LoginUseCase(repository))

        viewModel.onIntent(LoginUiIntent.UsernameChanged("juniar"))
        viewModel.onIntent(LoginUiIntent.PasswordChanged("secret123"))
        viewModel.onIntent(LoginUiIntent.Submit)

        viewModel.uiEffect.test {
            awaitItem() shouldBe LoginUiEffect.NavigateHome
            cancelAndIgnoreRemainingEvents()
        }
    }

    "login shows InvalidCredentials on wrong password" {
        val repository = repository()
        kotlinx.coroutines.runBlocking { repository.register("Nicolas", "juniar", "secret123") }
        val viewModel = LoginViewModel(LoginUseCase(repository))

        viewModel.onIntent(LoginUiIntent.UsernameChanged("juniar"))
        viewModel.onIntent(LoginUiIntent.PasswordChanged("wrong"))
        viewModel.onIntent(LoginUiIntent.Submit)

        viewModel.uiState.value.error shouldBe AuthFailure.Validation(AuthError.InvalidCredentials)
    }

    "login emits guest and register navigation effects" {
        val viewModel = LoginViewModel(LoginUseCase(repository()))
        viewModel.onIntent(LoginUiIntent.GuestClicked)
        viewModel.onIntent(LoginUiIntent.RegisterClicked)

        viewModel.uiEffect.test {
            awaitItem() shouldBe LoginUiEffect.NavigateGuestHome
            awaitItem() shouldBe LoginUiEffect.NavigateRegister
            cancelAndIgnoreRemainingEvents()
        }
    }

    "register validates password mismatch" {
        val viewModel = RegisterViewModel(RegisterUseCase(repository()))

        viewModel.onIntent(RegisterUiIntent.NameChanged("Nicolas"))
        viewModel.onIntent(RegisterUiIntent.UsernameChanged("juniar"))
        viewModel.onIntent(RegisterUiIntent.PasswordChanged("secret123"))
        viewModel.onIntent(RegisterUiIntent.ConfirmPasswordChanged("other123"))
        viewModel.onIntent(RegisterUiIntent.Submit)

        viewModel.uiState.value.error shouldBe AuthFailure.Validation(AuthError.PasswordMismatch)
    }

    "register creates account and navigates home" {
        val viewModel = RegisterViewModel(RegisterUseCase(repository()))

        viewModel.onIntent(RegisterUiIntent.NameChanged("Nicolas"))
        viewModel.onIntent(RegisterUiIntent.UsernameChanged("juniar"))
        viewModel.onIntent(RegisterUiIntent.PasswordChanged("secret123"))
        viewModel.onIntent(RegisterUiIntent.ConfirmPasswordChanged("secret123"))
        viewModel.onIntent(RegisterUiIntent.Submit)

        viewModel.uiEffect.test {
            awaitItem() shouldBe RegisterUiEffect.NavigateHome
            cancelAndIgnoreRemainingEvents()
        }
    }

    "profile shows user name and logout navigates to login" {
        val repository = repository()
        kotlinx.coroutines.runBlocking { repository.register("Nicolas", "juniar", "secret123") }
        val viewModel = ProfileViewModel(repository, LogoutUseCase(repository))

        viewModel.uiState.value.user?.name shouldBe "Nicolas"
        viewModel.onIntent(ProfileUiIntent.LogoutClicked)

        viewModel.uiEffect.test {
            awaitItem() shouldBe ProfileUiEffect.NavigateLogin
            cancelAndIgnoreRemainingEvents()
        }
        viewModel.uiState.value.user shouldBe null
    }
})
