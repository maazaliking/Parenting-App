require('dotenv').config();
const express = require('express');
const mongoose = require('mongoose');
const http = require('http');
const { Server } = require('socket.io');
const cors = require('cors');
const admin = require('firebase-admin');
const CryptoJS = require('crypto-js');

const Device = require('./models/Device');
const UsageLog = require('./models/UsageLog');
const Command = require('./models/Command');

const app = express();
const server = http.createServer(app);
const io = new Server(server, {
    cors: {
        origin: "*",
        methods: ["GET", "POST"]
    }
});

app.use(cors());
app.use(express.json());

// Initialize Firebase Admin
if (process.env.FCM_SERVICE_ACCOUNT_JSON) {
    try {
        const serviceAccount = require(process.env.FCM_SERVICE_ACCOUNT_JSON);
        admin.initializeApp({
            credential: admin.credential.cert(serviceAccount)
        });
        console.log("Firebase Admin Initialized");
    } catch (error) {
        console.error("Error initializing Firebase Admin:", error.message);
    }
}

// MongoDB Connection
mongoose.connect(process.env.MONGODB_URI)
    .then(() => console.log("Connected to MongoDB"))
    .catch(err => console.error("MongoDB Connection Error:", err));

// --- API ROUTES ---

// Device Registration
app.post('/api/devices/register', async (req, res) => {
    try {
        const { deviceId, deviceName, osVersion, fcmToken } = req.body;
        let device = await Device.findOne({ deviceId });
        
        if (device) {
            device.deviceName = deviceName;
            device.osVersion = osVersion;
            device.fcmToken = fcmToken;
            device.lastActive = Date.now();
        } else {
            device = new Device({ deviceId, deviceName, osVersion, fcmToken });
        }
        
        await device.save();
        res.status(200).json({ success: true, device });
    } catch (error) {
        res.status(500).json({ success: false, error: error.message });
    }
});

// Send Command via FCM
app.post('/api/commands/send', async (req, res) => {
    try {
        const { deviceId, type, payload } = req.body;
        const device = await Device.findOne({ deviceId });
        
        if (!device || !device.fcmToken) {
            return res.status(404).json({ success: false, error: "Device or FCM Token not found" });
        }

        const command = new Command({ deviceId, type, payload });
        await command.save();

        const message = {
            token: device.fcmToken,
            data: {
                type,
                payload: JSON.stringify(payload || {}),
                commandId: command._id.toString()
            },
            android: {
                priority: 'high'
            }
        };

        await admin.messaging().send(message);
        command.status = 'SENT';
        command.sentAt = Date.now();
        await command.save();

        res.status(200).json({ success: true, commandId: command._id });
    } catch (error) {
        res.status(500).json({ success: false, error: error.message });
    }
});

// Receive Logs (Encrypted)
app.post('/api/logs/usage', async (req, res) => {
    try {
        const { deviceId, encryptedData } = req.body;
        const bytes = CryptoJS.AES.decrypt(encryptedData, process.env.AES_SECRET);
        const decryptedData = JSON.parse(bytes.toString(CryptoJS.enc.Utf8));

        const logs = decryptedData.map(log => ({
            deviceId,
            packageName: log.packageName,
            appName: log.appName,
            startTime: log.startTime,
            endTime: log.endTime,
            duration: log.duration
        }));

        await UsageLog.insertMany(logs);
        res.status(200).json({ success: true });
    } catch (error) {
        res.status(500).json({ success: false, error: error.message });
    }
});

// --- SOCKET.IO ---
io.on('connection', (socket) => {
    console.log('Client connected:', socket.id);

    socket.on('join-room', (deviceId) => {
        socket.join(deviceId);
        console.log(`Socket ${socket.id} joined room ${deviceId}`);
    });

    // Handle real-time audio/screen snippets
    socket.on('stream-data', (data) => {
        const { deviceId, type, snippet } = data;
        // Broadcast to parents in the same room
        socket.to(deviceId).emit('receive-stream', { type, snippet });
    });

    socket.on('disconnect', () => {
        console.log('Client disconnected:', socket.id);
    });
});

const PORT = process.env.PORT || 5000;
server.listen(PORT, () => {
    console.log(`Server running on port ${PORT}`);
});
