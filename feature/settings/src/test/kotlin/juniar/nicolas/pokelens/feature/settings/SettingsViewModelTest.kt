package juniar.nicolas.pokelens.feature.settings

import app.cash.turbine.test
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import juniar.nicolas.pokelens.core.common.AppLanguage
import juniar.nicolas.pokelens.core.common.AppThemeMode
import juniar.nicolas.pokelens.core.domain.auth.AuthError
import juniar.nicolas.pokelens.core.domain.auth.AuthFailure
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

    fun loggedInAuth(): FakeAuthRepository = FakeAuthRepository().apply {
        kotlinx.coroutines.runBlocking { register("Nicolas", "juniar", "secret123") }
    }

    fun settingsVm(auth: FakeAuthRepository = FakeAuthRepository()) = SettingsViewModel(
        FakeSettingsRepository(),
        auth,
        FakeProfileImageStorage(),
        LogoutUseCase(auth),
    )

    "defaults to system theme and English" {
        val vm = settingsVm()
        vm.uiState.value.themeMode shouldBe AppThemeMode.SYSTEM
        vm.uiState.value.language shouldBe AppLanguage.ENGLISH
    }

    "selecting language persists tag without applying locale from ViewModel" {
        val settings = FakeSettingsRepository()
        val vm = SettingsViewModel(
            settings,
            FakeAuthRepository(),
            FakeProfileImageStorage(),
            LogoutUseCase(FakeAuthRepository()),
        )
        vm.onIntent(SettingsUiIntent.LanguageSelected(AppLanguage.INDONESIAN))
        dispatcher.scheduler.advanceUntilIdle()
        vm.uiState.value.language shouldBe AppLanguage.INDONESIAN
    }

    "selecting theme updates state" {
        val vm = settingsVm()
        vm.onIntent(SettingsUiIntent.ThemeSelected(AppThemeMode.DARK))
        vm.uiState.value.themeMode shouldBe AppThemeMode.DARK
    }

    "logout clears user and emits NavigateLogin" {
        val auth = loggedInAuth()
        val vm = settingsVm(auth)
        vm.uiState.value.user?.name shouldBe "Nicolas"
        vm.onIntent(SettingsUiIntent.LogoutClicked)
        vm.uiEffect.test {
            awaitItem() shouldBe SettingsUiEffect.NavigateLogin
            cancelAndIgnoreRemainingEvents()
        }
        vm.uiState.value.user shouldBe null
    }

    "change password validates mismatch inline" {
        val vm = ChangePasswordViewModel(ChangePasswordUseCase(loggedInAuth()))
        vm.onIntent(ChangePasswordUiIntent.CurrentPasswordChanged("secret123"))
        vm.onIntent(ChangePasswordUiIntent.NewPasswordChanged("newsecret123"))
        vm.onIntent(ChangePasswordUiIntent.ConfirmPasswordChanged("wrong"))
        vm.onIntent(ChangePasswordUiIntent.Submit)
        vm.uiState.value.confirmError shouldBe AuthError.PasswordMismatch
        vm.uiState.value.canSubmit shouldBe false
    }

    "change password emits Success effect on valid input" {
        val auth = loggedInAuth()
        val vm = ChangePasswordViewModel(ChangePasswordUseCase(auth))
        vm.onIntent(ChangePasswordUiIntent.CurrentPasswordChanged("secret123"))
        vm.onIntent(ChangePasswordUiIntent.NewPasswordChanged("newsecret123"))
        vm.onIntent(ChangePasswordUiIntent.ConfirmPasswordChanged("newsecret123"))
        vm.uiState.value.canSubmit shouldBe true
        vm.onIntent(ChangePasswordUiIntent.Submit)
        vm.uiEffect.test {
            awaitItem() shouldBe ChangePasswordUiEffect.Success
            cancelAndIgnoreRemainingEvents()
        }
    }

    "change password emits ShowMessage for wrong current password" {
        val vm = ChangePasswordViewModel(ChangePasswordUseCase(loggedInAuth()))
        vm.onIntent(ChangePasswordUiIntent.CurrentPasswordChanged("wrong"))
        vm.onIntent(ChangePasswordUiIntent.NewPasswordChanged("newsecret123"))
        vm.onIntent(ChangePasswordUiIntent.ConfirmPasswordChanged("newsecret123"))
        vm.onIntent(ChangePasswordUiIntent.Submit)
        vm.uiEffect.test {
            awaitItem() shouldBe ChangePasswordUiEffect.ShowMessage(
                AuthFailure.Validation(AuthError.CurrentPasswordWrong),
            )
            cancelAndIgnoreRemainingEvents()
        }
    }

    "settings emits NavigateChangePassword only when logged in" {
        val vm = settingsVm(loggedInAuth())
        vm.onIntent(SettingsUiIntent.ChangePasswordClicked)
        vm.uiEffect.test {
            awaitItem() shouldBe SettingsUiEffect.NavigateChangePassword
            cancelAndIgnoreRemainingEvents()
        }
    }

    "camera request emits LaunchCameraFile and gallery saves image path" {
        val auth = loggedInAuth()
        val vm = settingsVm(auth)
        vm.onIntent(SettingsUiIntent.CameraRequested)
        vm.uiEffect.test {
            awaitItem() shouldBe SettingsUiEffect.LaunchCameraFile("/tmp/camera_1.jpg")
            cancelAndIgnoreRemainingEvents()
        }
        vm.onIntent(SettingsUiIntent.GalleryImagePicked("content://gallery/1"))
        dispatcher.scheduler.advanceUntilIdle()
        vm.uiState.value.profileImageUrl shouldBe "/files/profile/user_1.jpg"
    }

    "camera photo saved commits file and updates profile image" {
        val auth = loggedInAuth()
        val vm = settingsVm(auth)
        vm.onIntent(SettingsUiIntent.CameraPhotoSaved("/tmp/camera_1.jpg"))
        dispatcher.scheduler.advanceUntilIdle()
        auth.profileImagePath shouldBe "user_1.jpg"
    }

    "language selection confirm saves tag and emits NavigateNext" {
        val vm = LanguageSelectionViewModel(FakeSettingsRepository(languageTag = null))
        vm.onIntent(LanguageSelectionUiIntent.LanguageSelected(AppLanguage.INDONESIAN))
        vm.onIntent(LanguageSelectionUiIntent.ConfirmClicked)
        vm.uiEffect.test {
            awaitItem() shouldBe LanguageSelectionUiEffect.NavigateNext("id")
            cancelAndIgnoreRemainingEvents()
        }
    }
})
