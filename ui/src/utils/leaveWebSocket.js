let leaveWs = null;
let reconnectTimer = null;
let currentOptions = null;

export function initLeaveWebSocket(
  role,
  studentId,
  onNewLeave,
  onAuditResult,
  onForumNotification,
  onForumUnreadSync
) {
  currentOptions = {
    role,
    studentId,
    onNewLeave,
    onAuditResult,
    onForumNotification,
    onForumUnreadSync,
  };

  if (leaveWs) {
    leaveWs.close();
  }

  leaveWs = new WebSocket("ws://localhost:8081/ws/leave");

  leaveWs.onopen = function () {
    console.log("请假 WebSocket 已连接");
    let registerMsg = { type: "register", role: role };
    if (studentId) {
      registerMsg.studentId = studentId;
    }
    leaveWs.send(JSON.stringify(registerMsg));
  };

  leaveWs.onmessage = function (event) {
    let msg = JSON.parse(event.data);
    console.log("收到推送:", msg);

    if (msg.type === "new_leave" && onNewLeave) {
      onNewLeave(msg.data);
    } else if (msg.type === "audit_result" && onAuditResult) {
      onAuditResult(msg.data);
    } else if (msg.type === "forum_notification" && onForumNotification) {
      onForumNotification(msg.data || {});
    } else if (msg.type === "forum_unread_sync" && onForumUnreadSync) {
      onForumUnreadSync(msg.data || {});
    }
  };

  leaveWs.onerror = function (error) {
    console.error("WebSocket 错误:", error);
  };

  leaveWs.onclose = function () {
    console.log("WebSocket 已断开，5秒后重连");
    reconnectTimer = setTimeout(() => {
      if (!currentOptions) return;
      initLeaveWebSocket(
        currentOptions.role,
        currentOptions.studentId,
        currentOptions.onNewLeave,
        currentOptions.onAuditResult,
        currentOptions.onForumNotification,
        currentOptions.onForumUnreadSync
      );
    }, 5000);
  };
}

export function closeLeaveWebSocket() {
  currentOptions = null;
  if (reconnectTimer) {
    clearTimeout(reconnectTimer);
  }
  if (leaveWs) {
    leaveWs.close();
    leaveWs = null;
  }
}
