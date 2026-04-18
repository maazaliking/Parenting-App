const mongoose = require('mongoose');

const UsageLogSchema = new mongoose.Schema({
    deviceId: { type: String, required: true },
    packageName: { type: String, required: true },
    appName: { type: String },
    startTime: { type: Date, required: true },
    endTime: { type: Date },
    duration: { type: Number }, // in seconds
}, { timestamps: true });

module.exports = mongoose.model('UsageLog', UsageLogSchema);
