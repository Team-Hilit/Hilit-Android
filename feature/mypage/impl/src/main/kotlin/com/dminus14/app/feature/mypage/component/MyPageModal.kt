@file:Suppress("TooManyFunctions")

package com.dminus14.app.feature.mypage.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dminus14.app.feature.mypage.MyPageModalType
import com.dminus14.designsystem.component.button.HilitButtonType
import com.dminus14.designsystem.component.button.HilitFixedBottomButton
import com.dminus14.designsystem.component.button.HilitFixedBottomDualButton
import com.dminus14.designsystem.component.button.HilitFixedBottomDualButtonType
import com.dminus14.designsystem.component.icon.HilitIcon
import com.dminus14.designsystem.component.icon.HilitIconAsset
import com.dminus14.designsystem.theme.HilitTheme

/**
 * 포트폴리오·로그아웃 관련 확인 모달.
 *
 * 확인 버튼은 [onConfirm]만 호출한다. 서버 응답을 받은 ViewModel이 [onClose]에 해당하는 상태
 * 변경(모달 닫기)을 직접 수행하므로, 이 컴포저블은 결과를 기다리지 않고 자동으로 닫지 않는다.
 * [isSubmitting]인 동안에는 두 버튼 모두 비활성으로 잠근다.
 */
@Suppress("LongParameterList")
@Composable
internal fun MyPageModal(
    type: MyPageModalType,
    onConfirm: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    count: Int? = null,
    isSubmitting: Boolean = false,
) {
    val content = type.content(count)

    Dialog(
        onDismissRequest = onClose,
        properties =
            DialogProperties(
                dismissOnBackPress = !isSubmitting,
                dismissOnClickOutside = !isSubmitting,
            ),
    ) {
        Column(
            modifier =
                modifier
                    .widthIn(max = 327.dp)
                    .fillMaxWidth()
                    .background(HilitTheme.colors.hilitWhite),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = content.title,
                    modifier = Modifier.fillMaxWidth(),
                    style = HilitTheme.typography.head4,
                    color = HilitTheme.colors.hilitBlack800,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = content.message,
                    modifier = Modifier.fillMaxWidth(),
                    style = HilitTheme.typography.body4,
                    color = HilitTheme.colors.gray600,
                    textAlign = TextAlign.Center,
                )
                content.notice?.let { notice ->
                    ModalNotice(notice)
                }
            }

            ModalButtons(
                dismissText = content.dismissText,
                confirmText = content.confirmText,
                isSubmitting = isSubmitting,
                onConfirm = onConfirm,
                onClose = onClose,
            )
        }
    }
}

@Composable
private fun ModalNotice(notice: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .fillMaxWidth()
                .background(HilitTheme.colors.gray50)
                .border(1.dp, HilitTheme.colors.gray100)
                .padding(12.dp),
    ) {
        HilitIcon(
            asset = HilitIconAsset.Info,
            contentDescription = "안내",
            tint = HilitTheme.colors.gray200,
        )
        Text(
            text = notice,
            style = HilitTheme.typography.body6,
            color = HilitTheme.colors.gray700,
        )
    }
}

@Composable
private fun ModalButtons(
    dismissText: String,
    confirmText: String?,
    isSubmitting: Boolean,
    onConfirm: () -> Unit,
    onClose: () -> Unit,
) {
    if (confirmText == null) {
        HilitFixedBottomButton(
            text = dismissText,
            type = HilitButtonType.Light,
            enabled = !isSubmitting,
            onClick = onClose,
        )
    } else {
        HilitFixedBottomDualButton(
            leftText = dismissText,
            rightText = confirmText,
            type = HilitFixedBottomDualButtonType.TwoColor,
            leftEnabled = !isSubmitting,
            rightEnabled = !isSubmitting,
            onLeftClick = onClose,
            onRightClick = onConfirm,
        )
    }
}

private data class ModalContent(
    val title: String,
    val message: String,
    val notice: String? = null,
    val dismissText: String = "취소",
    val confirmText: String? = null,
)

private fun MyPageModalType.content(count: Int?): ModalContent =
    when (this) {
        MyPageModalType.PortfolioDelete -> {
            ModalContent(
                title = "포트폴리오를 삭제하시겠어요?",
                message = "포트폴리오 파일이 삭제되어도\n지난 면접 리포트는 그대로 남아요.",
                notice = "이번 달 남은 삭제 기회 ${count ?: 0}번",
                confirmText = "삭제",
            )
        }

        MyPageModalType.PortfolioDeleteUnavailable -> {
            ModalContent(
                title = "포트폴리오를 삭제할 수 없어요",
                message = "현재 면접이 진행되고 있어요.\n면접이 끝나면 다시 삭제를 시도해주세요.",
                dismissText = "확인",
            )
        }

        MyPageModalType.UploadAlreadyCompleted -> {
            ModalContent(
                title = "업로드가 이미 완료됐어요",
                message = "취소하기 전에 처리가 끝나 그대로 등록했어요.",
                dismissText = "확인",
            )
        }

        MyPageModalType.Logout -> {
            ModalContent(
                title = "로그아웃하시겠어요?",
                message = "언제든 다시 로그인할 수 있어요.",
                confirmText = "로그아웃",
            )
        }

        MyPageModalType.WithdrawalNotice, MyPageModalType.WithdrawalConfirm -> {
            // 탈퇴 모달은 MyPageWithdrawalModal이 별도로 그린다.
            ModalContent(title = "", message = "")
        }

        MyPageModalType.WithdrawalBlocked -> {
            ModalContent(
                title = "탈퇴할 수 없어요",
                message = "현재 면접이 진행되고 있어요.\n면접이 끝나면 다시 시도해주세요.",
                dismissText = "확인",
            )
        }
    }

@Preview(showBackground = true)
@Composable
private fun MyPagePortfolioDeleteModalPreview() {
    HilitTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            MyPageModal(type = MyPageModalType.PortfolioDelete, onConfirm = {}, onClose = {})
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MyPageDeleteUnavailableModalPreview() {
    HilitTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            MyPageModal(
                type = MyPageModalType.PortfolioDeleteUnavailable,
                onConfirm = {},
                onClose = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MyPageUploadAlreadyCompletedModalPreview() {
    HilitTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            MyPageModal(
                type = MyPageModalType.UploadAlreadyCompleted,
                onConfirm = {},
                onClose = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MyPageLogoutModalPreview() {
    HilitTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            MyPageModal(type = MyPageModalType.Logout, onConfirm = {}, onClose = {})
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MyPageLogoutSubmittingModalPreview() {
    HilitTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            MyPageModal(
                type = MyPageModalType.Logout,
                onConfirm = {},
                onClose = {},
                isSubmitting = true,
            )
        }
    }
}
