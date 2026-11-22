package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.NodeRole
import com.example.viewmodel.MeshViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app_name string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("P2P Mesh Share", appName)
    }

    @Test
    fun `viewModel switches roles and enforces peer admin controls`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = MeshViewModel(app)

        assertEquals(NodeRole.UNSELECTED, viewModel.uiState.value.role)

        viewModel.selectRole(NodeRole.HOST)
        assertEquals(NodeRole.HOST, viewModel.uiState.value.role)

        val initialPeers = viewModel.uiState.value.activePeers
        assertTrue(initialPeers.isNotEmpty())
        val firstPeerId = initialPeers.first().peerId

        viewModel.togglePeerInternetAccess(firstPeerId, false)
        assertFalse(
            viewModel.uiState.value.activePeers.first { it.peerId == firstPeerId }.allowInternetAccess
        )

        viewModel.kickPeer(firstPeerId)
        assertTrue(
            viewModel.uiState.value.activePeers.none { it.peerId == firstPeerId }
        )
    }
}
