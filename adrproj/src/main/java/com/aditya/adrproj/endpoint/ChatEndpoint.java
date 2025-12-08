//package com.aditya.adrproj.endpoint;
//
//import java.io.IOException;
//import java.util.Map;
//import java.util.concurrent.ConcurrentHashMap;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.fasterxml.jackson.databind.node.ObjectNode;
//
//import jakarta.websocket.OnClose;
//import jakarta.websocket.OnError;
//import jakarta.websocket.OnMessage;
//import jakarta.websocket.OnOpen;
//import jakarta.websocket.Session;
//import jakarta.websocket.server.ServerEndpoint;
//
//@ServerEndpoint("/chat")
//public class ChatEndpoint {
//
//    private static final Logger log = LoggerFactory.getLogger(ChatEndpoint.class);
//
//    /** Stores sessionId → Session */
//    private static final Map<String, Session> sessions = new ConcurrentHashMap<>();
//
//    /** Stores username → sessionId */
//    private static final Map<String, String> connectedUsers = new ConcurrentHashMap<>();
//
//    private static final ObjectMapper mapper = new ObjectMapper();
//
//
//    /* ============================================================
//                       🔗 ON NEW CONNECTION
//     ============================================================ */
//    @OnOpen
//    public void onOpen(Session session) {
//        log.info("🔗 New WebSocket connection opened: {}", session.getId());
//        sessions.put(session.getId(), session);
//    }
//
//
//    /* ============================================================
//                       📩 MESSAGE HANDLING
//     ============================================================ */
//    @OnMessage
//    public void onMessage(String raw, Session session) throws IOException {
//
//        JsonNode msgObj = mapper.readTree(raw);
//        String type = msgObj.get("type").asText();
//
//        switch (type) {
//
//            case "JOIN":
//                handleJoin(msgObj.get("sender").asText(), session);
//                break;
//
//            case "CHAT":
//                broadcast(raw); // public message
//                break;
//
//            case "PRIVATE":
//                handlePrivateMessage(msgObj, session);
//                break;
//
//            case "PING":
//                handlePing(session);
//                break;
//
//            default:
//                log.warn("⚠ Unknown message type: {}", type);
//        }
//    }
//
//
//    /* ============================================================
//                       ❌ ON DISCONNECT
//     ============================================================ */
//    @OnClose
//    public void onClose(Session session) {
//        String sessionId = session.getId();
//
//        // Remove user from user map
//        connectedUsers.entrySet()
//                .removeIf(entry -> entry.getValue().equals(sessionId));
//
//        sessions.remove(sessionId);
//
//        broadcastUserList();
//
//        log.info("❌ WebSocket closed: {}", sessionId);
//    }
//
//
//    /* ============================================================
//                       ⚠ ERROR HANDLING
//     ============================================================ */
//    @OnError
//    public void onError(Session session, Throwable error) {
//        log.error("⚠️ WebSocket Error: {}", error.getMessage());
//    }
//
//
//    /* ============================================================
//                       🧩 JOIN HANDLER
//     ============================================================ */
//    private void handleJoin(String username, Session session) {
//        connectedUsers.put(username, session.getId());
//        broadcastUserList();
//
//        log.info("👤 User joined: {} (session={})", username, session.getId());
//    }
//
//
//    /* ============================================================
//                       🔒 PRIVATE MESSAGING
//     ============================================================ */
//    private void handlePrivateMessage(JsonNode msgObj, Session senderSession) {
//
//        try {
//            String sender = msgObj.get("sender").asText();
//            String target = msgObj.get("target").asText();
//            String content = msgObj.get("content").asText();
//
//            if (!connectedUsers.containsKey(target)) {
//                sendError(senderSession, "User '" + target + "' is offline.");
//                return;
//            }
//
//            ObjectNode dm = mapper.createObjectNode();
//            dm.put("type", "PRIVATE");
//            dm.put("sender", sender);
//            dm.put("target", target);
//            dm.put("content", content);
//
//            String json = dm.toString();
//
//            // send to receiver
//            Session receiverSession = sessions.get(connectedUsers.get(target));
//            if (receiverSession != null && receiverSession.isOpen()) {
//                receiverSession.getBasicRemote().sendText(json);
//            }
//
//            // send back to sender
//            senderSession.getBasicRemote().sendText(json);
//
//            log.info("🔒 PRIVATE {} → {}: {}", sender, target, content);
//
//        } catch (Exception e) {
//            log.error("❌ Failed to process private message", e);
//        }
//    }
//
//
//    /* ============================================================
//                       💓 PING-PONG HANDLER
//     ============================================================ */
//    private void handlePing(Session session) {
//        try {
//            ObjectNode pong = mapper.createObjectNode();
//            pong.put("type", "PONG");
//            session.getBasicRemote().sendText(pong.toString());
//        } catch (Exception ignored) {}
//    }
//
//
//    /* ============================================================
//                       📢 PUBLIC BROADCAST
//     ============================================================ */
//    private void broadcast(String message) {
//        sessions.values().forEach(s -> {
//            try {
//                s.getBasicRemote().sendText(message);
//            } catch (Exception ignored) {}
//        });
//    }
//
//
//    /* ============================================================
//                       👥 USER LIST UPDATES
//     ============================================================ */
//    private void broadcastUserList() {
//        try {
//            ObjectNode msg = mapper.createObjectNode();
//            msg.put("type", "USER_LIST");
//
//            msg.set("users", mapper.valueToTree(connectedUsers.keySet()));
//
//            broadcast(msg.toString());
//            log.info("👥 Updated user list sent to all.");
//
//        } catch (Exception ignored) {}
//    }
//
//
//    /* ============================================================
//                       ❌ ERROR TO SENDER ONLY
//     ============================================================ */
//    private void sendError(Session session, String errorMsg) {
//        try {
//            ObjectNode err = mapper.createObjectNode();
//            err.put("type", "ERROR");
//            err.put("message", errorMsg);
//            session.getBasicRemote().sendText(err.toString());
//        } catch (Exception ignored) {}
//    }
//
//}
package com.aditya.adrproj.endpoint;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

@ServerEndpoint("/chat")
public class ChatEndpoint {

    private static final Logger log = LoggerFactory.getLogger(ChatEndpoint.class);

    /* -----------------------------------------------------------
       🌐 ACTIVE CONNECTIONS
    ------------------------------------------------------------ */
    private static final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private static final Map<String, String> connectedUsers = new ConcurrentHashMap<>();
    private static final ObjectMapper mapper = new ObjectMapper();


    /* -----------------------------------------------------------
       🔗 ON NEW CONNECTION
    ------------------------------------------------------------ */
    @OnOpen
    public void onOpen(Session session) {
        log.info("🔗 Connected: {}", session.getId());
        sessions.put(session.getId(), session);
    }


    /* -----------------------------------------------------------
       📩 ON MESSAGE RECEIVED
    ------------------------------------------------------------ */
    @OnMessage
    public void onMessage(String raw, Session session) throws IOException {

        JsonNode msgObj = mapper.readTree(raw);
        String type = msgObj.get("type").asText();

        switch (type) {

            case "JOIN":
                handleJoin(msgObj.get("sender").asText(), session);
                break;

            case "CHAT":
                handlePublicChat(msgObj, session);
                break;

            case "PRIVATE":
                handlePrivateMessage(msgObj, session);
                break;

            case "PING":
                handlePing(session);
                break;

            default:
                log.warn("⚠ Unknown type: {}", type);
        }
    }


    /* -----------------------------------------------------------
       ❌ ON DISCONNECT
    ------------------------------------------------------------ */
    @OnClose
    public void onClose(Session session) {
        String sessionId = session.getId();

        connectedUsers.entrySet()
                .removeIf(entry -> entry.getValue().equals(sessionId));

        sessions.remove(sessionId);

        broadcastUserList();

        log.info("❌ Closed: {}", sessionId);
    }


    /* -----------------------------------------------------------
       ⚠ ERROR HANDLER
    ------------------------------------------------------------ */
    @OnError
    public void onError(Session session, Throwable err) {
        log.error("⚠ Error in session {}: {}", 
                   session != null ? session.getId() : "null",
                   err.getMessage());
    }


    /* -----------------------------------------------------------
       👤 JOIN HANDLER
    ------------------------------------------------------------ */
    private void handleJoin(String username, Session session) {
        connectedUsers.put(username, session.getId());
        broadcastUserList();

        log.info("👤 {} joined (session={})", username, session.getId());
    }


    /* -----------------------------------------------------------
       🌍 PUBLIC CHAT HANDLER
       Adds msgId, returns receipt to sender
    ------------------------------------------------------------ */
    private void handlePublicChat(JsonNode msgObj, Session session) throws IOException {

        String msgId = UUID.randomUUID().toString();

        ObjectNode enriched = mapper.createObjectNode();
        enriched.put("type", "CHAT");
        enriched.put("msgId", msgId);
        enriched.put("sender", msgObj.get("sender").asText());
        enriched.put("content", msgObj.get("content").asText());
        enriched.put("status", "DELIVERED");

        broadcast(enriched.toString());

        log.info("🌍 PUBLIC {}: {}", enriched.get("sender").asText(),
                                   enriched.get("content").asText());
    }


    /* -----------------------------------------------------------
       🔒 PRIVATE MESSAGE HANDLER
       Adds msgId, ensures delivery status, sends to both sides
    ------------------------------------------------------------ */
    private void handlePrivateMessage(JsonNode msgObj, Session senderSession) {

        try {
            String sender = msgObj.get("sender").asText();
            String receiver = msgObj.get("target").asText();
            String content = msgObj.get("content").asText();

            if (!connectedUsers.containsKey(receiver)) {
                sendError(senderSession, "User '" + receiver + "' is offline.");
                return;
            }

            String msgId = UUID.randomUUID().toString();

            ObjectNode dm = mapper.createObjectNode();
            dm.put("type", "PRIVATE");
            dm.put("msgId", msgId);
            dm.put("sender", sender);
            dm.put("receiver", receiver);
            dm.put("content", content);
            dm.put("status", "DELIVERED");

            String json = dm.toString();

            // Send to receiver
            Session receiverSession =
                    sessions.get(connectedUsers.get(receiver));
            if (receiverSession != null && receiverSession.isOpen()) {
                receiverSession.getBasicRemote().sendText(json);
            }

            // Send back to sender (for UI updates)
            senderSession.getBasicRemote().sendText(json);

            log.info("🔒 PRIVATE {} → {}: {}", sender, receiver, content);

        } catch (Exception e) {
            log.error("❌ Private msg error", e);
        }
    }


    /* -----------------------------------------------------------
       💓 PING-PONG
    ------------------------------------------------------------ */
    private void handlePing(Session session) {
        try {
            ObjectNode pong = mapper.createObjectNode();
            pong.put("type", "PONG");
            session.getBasicRemote().sendText(pong.toString());
        } catch (Exception ignored) {}
    }


    /* -----------------------------------------------------------
       📢 BROADCAST TO ALL
    ------------------------------------------------------------ */
    private void broadcast(String message) {
        sessions.values().forEach(s -> {
            try {
                if (s.isOpen()) {
                    s.getBasicRemote().sendText(message);
                }
            } catch (Exception ignored) {}
        });
    }


    /* -----------------------------------------------------------
       👥 SEND USER LIST TO ALL
    ------------------------------------------------------------ */
    private void broadcastUserList() {
        try {
            ObjectNode msg = mapper.createObjectNode();
            msg.put("type", "USER_LIST");
            msg.set("users", mapper.valueToTree(connectedUsers.keySet()));

            broadcast(msg.toString());

            log.info("👥 User list updated.");
        } catch (Exception ignored) {}
    }


    /* -----------------------------------------------------------
       ❌ SEND ERROR TO SENDER
    ------------------------------------------------------------ */
    private void sendError(Session session, String errorMsg) {
        try {
            ObjectNode err = mapper.createObjectNode();
            err.put("type", "ERROR");
            err.put("message", errorMsg);
            session.getBasicRemote().sendText(err.toString());
        } catch (Exception ignored) {}
    }
}
