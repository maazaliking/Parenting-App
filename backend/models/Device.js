const mongoose = require('mongoose');

const DeviceSchema = new mongoose.Schema({
    deviceId: { type: String, required: true, unique: true },
    deviceName: { type: String, required: true },
    osVersion: { type: String },
    fcmToken: { type: String },
    isStealthMode: { type: Boolean, default: false },
    lastActive: { type: Date, default: Date.now },
    batteryLevel: { type: Number },
    location: {
        latitude: { type: Number },
        longitude: { type: Number },
        updatedAt: { type: Date }
    }
}, { timestamps: true });

module.exports = mongoose.model('Device', DeviceSchema);
