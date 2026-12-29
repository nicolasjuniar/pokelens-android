package juniar.nicolas.pokelens.feature.settings

import app.cash.turbine.test
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import juniar.nicolas.pokelens.core.common.AppLanguage
import juniar.nicolas.pokelens.core.common.AppThemeMode
import juniar.nicolas.pokelens.core.domain.auth.AuthError
import juniar.nicolas.pokelens.core.domain.auth.AuthFailure
import juniar.nicolas.pokelens.core.domain.settings.LocaleController
import juniar.nicolas.pokelens.core.domain.usecase.ChangePasswordUseCase
import juniar.nicolas.pokelens.core.domain.usecase.LogoutUseCase
import juniar.nicolas.pokelens.core.testing.FakeAuthRepository
import juniar.nicolas.pokelens.core.testing.FakeProfileImageStorage
import juniar.nicolas.pokelens.core.testing.FakeSettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

class SettingsViewModelTest : StringSpec({
    val dispatcher = UnconfinedTestDispatcher()
    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec { Dispatchers.resetMain() }

    "defaults to system theme and English" {
        val settings = FakeSettingsRepository(languageTag = "en", themeMode = AppThemeMode.SYSTEM)
        val viewModel = SettingsViewModel(
            settings,
            FakeAuthRepository(),
            FakeProfileImageStorage(),
            LocaleController {},
            LogoutUseCase(FakeAuthRepository()),
        )

        viewModel.uiState.value.themeMode shouldBe AppThemeMode.SYSTEM
        viewModel.uiState.value.language shouldBe AppLanguage.ENGLISH
    }

    "selecting language applies locale and updates state" {
        val settings = FakeSettingsRepository()
        val applied = mutableListOf<String>()
        val viewModel = SettingsViewModel(
            settings,
            FakeAuthRepository(),
            FakeProfileImageStorage(),
            LocaleController { applied.add(it) },
            LogoutUseCase(FakeAuthRepository()),
        )

        viewModel.onIntent(SettingsUiIntent.LanguageSelected(AppLanguage.INDONESIAN))

        applied shouldBe listOf("id")
        viewModel.uiState.value.language shouldBe AppLanguage.INDONESIAN
    }

    "selecting theme updates state" {
        val settings = FakeSettingsRepository()
        val viewModel = SettingsViewModel(
            settings,
            FakeAuthRepository(),
            FakeProfileImageStorage(),
            LocaleController {},
            LogoutUseCase(FakeAuthRepository()),
        )

        viewModel.onIntent(SettingsUiIntent.ThemeSelected(AppThemeMode.DARK))

        viewModel.uiState.value.themeMode shouldBe AppThemeMode.DARK
    }

    "logout clears user and emits NavigateLogin" {
        val auth = FakeAuthRepository()
        kotlinx.coroutines.runBlocking { auth.register("Nicolas", "juniar", "secret123") }
        val viewModel = SettingsViewModel(
            FakeSettingsRepository(),
            auth,
            FakeProfileImageStorage(),
            LocaleController {},
            LogoutUseCase(auth),
        )

        viewModel.uiState.value.user?.name shouldBe "Nicolas"
        viewModel.onIntent(SettingsUiIntent.LogoutClicked)

        viewModel.uiEffect.test {
            awaitItem() shouldBe SettingsUiEffect.NavigateLogin
            cancelAndIgnoreRemainingEvents()
        }
        viewModel.uiState.value.user shouldBe null
    }

    "change password validates mismatch and success" {
        val auth = FakeAuthRepository()
        kotlinx.coroutines.runBlocking { auth.register("Nicolas", "juniar", "secret123") }
        val viewModel = ChangePasswordViewModel(ChangePasswordUseCase(auth))

        viewModel.onIntent(ChangePasswordUiIntent.CurrentPasswordChanged("secret123"))
        viewModel.onIntent(ChangePasswordUiIntent.NewPasswordChanged("newsecret123"))
        viewModel.onIntent(ChangePasswordUiIntent.ConfirmPasswordChanged("wrong"))
        viewModel.onIntent(ChangePasswordUiIntent.Submit)
        viewModel.uiState.value.error shouldBe AuthFailure.Validation(AuthError.PasswordMismatch)

        viewModel.onIntent(ChangePasswordUiIntent.ConfirmPasswordChanged("newsecret123"))
        viewModel.onIntent(ChangePasswordUiIntent.Submit)
        viewModel.uiState.value.success shouldBe true
        viewModel.uiState.value.error shouldBe null
    }

    "change password rejects wrong current password" {
        val auth = FakeAuthRepository()
        kotlinx.coroutines.runBlocking { auth.register("Nicolas", "juniar", "secret123") }
        val viewModel = ChangePasswordViewModel(ChangePasswordUseCase(auth))

        viewModel.onIntent(ChangePasswordUiIntent.CurrentPasswordChanged("wrong"))
        viewModel.onIntent(ChangePasswordUiIntent.NewPasswordChanged("newsecret123"))
        viewModel.onIntent(ChangePasswordUiIntent.ConfirmPasswordChanged("newsecret123"))
        viewModel.onIntent(ChangePasswordUiIntent.Submit)

        viewModel.uiState.value.error shouldBe AuthFailure.Validation(AuthError.CurrentPasswordWrong)
    }

    "settings emits NavigateChangePassword only when logged in" {
        val auth = FakeAuthRepository()
        kotlinx.coroutines.runBlocking { auth.register("Nicolas", "juniar", "secret123") }
        val viewModel = SettingsViewModel(
            FakeSettingsRepository(),
            auth,
            FakeProfileImageStorage(),
            LocaleController {},
            LogoutUseCase(auth),
        )
        viewModel.onIntent(SettingsUiIntent.ChangePasswordClicked)

        viewModel.uiEffect.test {
            awaitItem() shouldBe SettingsUiEffect.NavigateChangePassword
            cancelAndIgnoreRemainingEvents()
        }
    }

    "camera request emits LaunchCameraFile only when logged in" {
        val auth = FakeAuthRepository()
        kotlinx.coroutines.runBlocking { auth.register("Nicolas", "juniar", "secret123") }
        val viewModel = SettingsViewModel(
            FakeSettingsRepository(),
            auth,
            FakeProfileImageStorage(),
            LocaleController {},
            LogoutUseCase(auth),
        )

        viewModel.onIntent(SettingsUiIntent.CameraRequested)

        viewModel.uiEffect.test {
            awaitItem() shouldBe SettingsUiEffect.LaunchCameraFile("/tmp/camera_1.jpg")
            cancelAndIgnoreRemainingEvents()
        }
    }

    "gallery image updates profile image path and resolved URL" {
        val auth = FakeAuthRepository()
        kotlinx.coroutines.runBlocking { auth.register("Nicolas", "juniar", "secret123") }
        val viewModel = SettingsViewModel(
            FakeSettingsRepository(),
            auth,
            FakeProfileImageStorage(),
            LocaleController {},
            LogoutUseCase(auth),
        )

        viewModel.onIntent(SettingsUiIntent.GalleryImagePicked("content://gallery/1"))

        dispatcher.scheduler.advanceUntilIdle()
        viewModel.uiState.value.profileImageUrl shouldBe "/files/profile/user_1.jpg"
        auth.profileImagePath shouldBe "user_1.jpg"
    }

    "camera photo saved commits file and updates profile image" {
        val auth = FakeAuthRepository()
        kotlinx.coroutines.runBlocking { auth.register("Nicolas", "juniar", "secret123") }
        val viewModel = SettingsViewModel(
            FakeSettingsRepository(),
            auth,
            FakeProfileImageStorage(),
            LocaleController {},
            LogoutUseCase(auth),
        )

        viewModel.onIntent(SettingsUiIntent.CameraPhotoSaved("/tmp/camera_1.jpg"))

        dispatcher.scheduler.advanceUntilIdle()
        auth.profileImagePath shouldBe "user_1.jpg"
    }

    "language selection confirm saves tag and emits NavigateNext" {
        val settings = FakeSettingsRepository(languageTag = null)
        val applied = mutableListOf<String>()
        val viewModel = LanguageSelectionViewModel(settings, LocaleController { applied.add(it) })

        viewModel.onIntent(LanguageSelectionUiIntent.LanguageSelected(AppLanguage.INDONESIAN))
        viewModel.onIntent(LanguageSelectionUiIntent.ConfirmClicked)

        applied shouldBe listOf("id")
        viewModel.uiEffect.test {
            awaitItem() shouldBe LanguageSelectionUiEffect.NavigateNext("id")
            cancelAndIgnoreRemainingEvents()
        }
    }
})
