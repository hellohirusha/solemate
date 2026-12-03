const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const logger = require("firebase-functions/logger");
const admin = require("firebase-admin");

admin.initializeApp();

const db = admin.firestore();

function notificationChannel(type) {
  if (type === "ORDER_UPDATE") return "orders_channel";
  if (type === "SELLER_ALERT" || type === "APPROVAL") return "seller_alerts_channel";
  return "promotions_channel";
}

exports.deliverUserNotification = onDocumentCreated(
  "notifications/{notificationId}",
  async (event) => {
    const snapshot = event.data;
    if (!snapshot) return;

    const notification = snapshot.data();
    const recipientId = notification.recipientId;
    if (typeof recipientId !== "string" || recipientId.length === 0) return;

    const userRef = db.collection("users").doc(recipientId);
    const userSnapshot = await userRef.get();
    const token = userSnapshot.get("fcmToken");
    if (typeof token !== "string" || token.length === 0) {
      logger.info("No FCM token is registered for notification recipient", { recipientId });
      return;
    }

    const title = typeof notification.title === "string" ? notification.title : "SoleMate";
    const body = typeof notification.body === "string" ? notification.body : "";
    const type = typeof notification.type === "string" ? notification.type : "";
    const referenceId = typeof notification.referenceId === "string"
      ? notification.referenceId
      : "";

    try {
      await admin.messaging().send({
        token,
        notification: { title, body },
        data: {
          title,
          body,
          type,
          refId: referenceId,
          notificationId: event.params.notificationId
        },
        android: {
          priority: "high",
          notification: {
            channelId: notificationChannel(type),
            sound: "default"
          }
        }
      });
    } catch (error) {
      logger.error("Unable to deliver SoleMate notification", {
        notificationId: event.params.notificationId,
        errorCode: error.code
      });

      if (error.code === "messaging/registration-token-not-registered"
          || error.code === "messaging/invalid-registration-token") {
        await userRef.update({ fcmToken: admin.firestore.FieldValue.delete() });
      }
    }
  }
);
