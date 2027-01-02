package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.ContentReport
import com.example.data.CreateRoomRequest
import com.example.data.DirectMessage
import com.example.data.DynamicEventRecord
import com.example.data.FollowerEdge
import com.example.data.FriendRequestRecord
import com.example.data.MomentComment
import com.example.data.NotificationItem
import com.example.data.PromoBanner
import com.example.data.SocialAppRepository
import com.example.data.UserProfile
import com.example.data.friendlyFirestoreMessage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SocialAppViewModel(
    private val repo: SocialAppRepository,
    val currentUserId: String,
    private val isSuperAdmin: Boolean = false,
    private val onFeedback: (String) -> Unit,
) : ViewModel() {

    private val _language = MutableStateFlow(AppLanguage.EN)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()
    fun toggleLanguage() {
        _language.value = if (_language.value == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN
    }

    private val _busy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _busy.asStateFlow()

    val banners: StateFlow<List<PromoBanner>> =
        repo.observeBanners().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val events: StateFlow<List<DynamicEventRecord>> =
        repo.observeEvents().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val following: StateFlow<List<FollowerEdge>> =
        repo.observeFollowing(currentUserId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val friendRequests: StateFlow<List<FriendRequestRecord>> =
        repo.observeFriendRequests(currentUserId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val directMessages: StateFlow<List<DirectMessage>> =
        repo.observeDirectMessages(currentUserId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val notifications: StateFlow<List<NotificationItem>> =
        repo.observeNotifications(currentUserId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val reports: StateFlow<List<ContentReport>> =
        if (isSuperAdmin) {
            repo.observeReports().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else {
            MutableStateFlow(emptyList())
        }

    private val _activeMomentId = MutableStateFlow("")
    fun bindCommentMoment(momentId: String) {
        _activeMomentId.value = momentId
    }

    val activeMomentComments: StateFlow<List<MomentComment>> =
        _activeMomentId.flatMapLatest { id ->
            if (id.isBlank()) flowOf(emptyList()) else repo.observeMomentComments(id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private fun runMsg(block: suspend () -> Result<String>, onOk: () -> Unit = {}) {
        viewModelScope.launch {
            _busy.value = true
            val res = block()
            _busy.value = false
            res.onSuccess { msg ->
                if (msg.isNotBlank()) onFeedback(msg)
                onOk()
            }.onFailure { err ->
                onFeedback(friendlyFirestoreMessage(err, err.localizedMessage ?: "Action failed"))
            }
        }
    }

    fun createConfiguredRoom(req: CreateRoomRequest, profile: UserProfile?, onRoomCreated: (String) -> Unit) {
        val p = profile ?: return onFeedback("Profile is still loading.")
        viewModelScope.launch {
            _busy.value = true
            val res = repo.createConfiguredRoom(req, p, isAdmin = isSuperAdmin)
            _busy.value = false
            res.onSuccess { roomId ->
                onFeedback("Room '${req.title}' is LIVE!")
                onRoomCreated(roomId)
            }.onFailure { err ->
                onFeedback(friendlyFirestoreMessage(err, err.localizedMessage ?: "Could not create room."))
            }
        }
    }

    fun toggleFollow(hostId: String, hostName: String, currentlyFollowing: Boolean) =
        runMsg({ repo.toggleFollow(hostId, hostName, currentlyFollowing) })

    fun addComment(momentId: String, authorName: String, text: String) {
        viewModelScope.launch {
            repo.addMomentComment(momentId, authorName, text).onFailure {
                onFeedback(friendlyFirestoreMessage(it, "Could not post comment."))
            }
        }
    }

    fun report(targetType: String, targetId: String, reason: String) =
        runMsg({ repo.submitReport(targetType, targetId, reason) })

    fun resolveReport(reportId: String) =
        runMsg({ repo.resolveReport(reportId).map { "Report marked resolved." } })

    fun sendFriendRequest(profile: UserProfile?, target: UserProfile) {
        val p = profile ?: return
        runMsg({ repo.sendFriendRequest(p, target) })
    }

    fun respondFriendRequest(req: FriendRequestRecord, accept: Boolean) =
        runMsg({ repo.respondFriendRequest(req, accept) })

    fun sendDirectMessage(senderName: String, receiverId: String, text: String, msgKind: String = "TEXT") {
        viewModelScope.launch {
            repo.sendDirectMessage(senderName, receiverId, text, msgKind).onFailure {
                onFeedback(friendlyFirestoreMessage(it, "Could not send message."))
            }
        }
    }

    fun reactDirectMessage(msgId: String, emoji: String) {
        viewModelScope.launch { repo.reactDirectMessage(msgId, emoji) }
    }

    fun deleteDirectMessage(msgId: String) {
        viewModelScope.launch { repo.deleteDirectMessage(msgId) }
    }

    fun saveBanner(banner: PromoBanner, onOk: () -> Unit = {}) =
        runMsg({ repo.saveBanner(banner) }, onOk)

    fun deleteBanner(bannerId: String) =
        runMsg({ repo.deleteBanner(bannerId).map { "Banner deleted." } })

    fun createEvent(title: String, category: String, description: String, rewards: String, onOk: () -> Unit = {}) =
        runMsg({ repo.createEvent(title, category, description, rewards) }, onOk)

    fun sendOfficialNotice(
        title: String,
        body: String,
        targetCategory: String = "ALL",
        onOk: () -> Unit = {},
    ) = runMsg({ repo.sendOfficialNotice(title, body, targetCategory) }, onOk)

    fun sendManagerNotice(
        title: String,
        body: String,
        targetCountry: String = "GLOBAL",
        onOk: () -> Unit = {},
    ) = runMsg({ repo.sendManagerNotice(title, body, targetCountry) }, onOk)
}
