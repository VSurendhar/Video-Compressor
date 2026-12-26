package com.voiddeveleopers.videocompressor.feature.settings

import com.voiddeveleopers.videocompressor.feature.settings.domain.SettingsRepository
import com.voiddeveleopers.videocompressor.feature.settings.models.Codec
import com.voiddeveleopers.videocompressor.feature.settings.models.Settings
import com.voiddeveleopers.videocompressor.feature.settings.presentation.components.SettingsAction
import com.voiddeveleopers.videocompressor.feature.settings.presentation.viewmodel.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeSettingsRepository : SettingsRepository {
    override val settings = MutableStateFlow(Settings())
    override fun update(transform: (Settings) -> Settings) {
        settings.value = transform(settings.value)
    }
    override fun setSaveFolder(uri: String) = update { it.copy(saveFolderUri = uri) }
}

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val repository = FakeSettingsRepository()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun choicesAreSaved() {
        val viewModel = SettingsViewModel(repository)

        viewModel.onAction(SettingsAction.OnCodecPick(Codec.Av1))
        viewModel.onAction(SettingsAction.OnKeepDateChange(false))
        viewModel.onAction(SettingsAction.OnSaveFolderPick("content://folder"))

        val expected = Settings(codec = Codec.Av1, keepDateAndLocation = false, saveFolderUri = "content://folder")
        assertEquals(expected, repository.settings.value)
        assertEquals(expected, viewModel.state.value.settings)
    }

    @Test
    fun notifySwitchIsOnOnlyWhileNotificationsAreAllowed() {
        val viewModel = SettingsViewModel(repository)
        viewModel.onAction(SettingsAction.OnNotifyChange(true))
        assertFalse(viewModel.state.value.notifyOn)

        viewModel.onAction(SettingsAction.OnNotificationCheck(true))
        assertTrue(viewModel.state.value.notifyOn)

        viewModel.onAction(SettingsAction.OnNotificationCheck(false))
        assertFalse(viewModel.state.value.notifyOn)
    }
}
