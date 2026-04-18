const mongoose = require('mongoose');

const CommandSchema = new mongoose.Schema({
    deviceId: { type: String, required: true },
    type: { 
        type: String, 
        enum: ['LOCK', 'WIPE', 'HIDE_ICON', 'SHOW_ICON', 'FETCH_LOCATION', 'START_STREAM', 'STOP_STREAM'],
        required: true 
    },
    payload: { type: mongoose.Schema.Types.Mixed },
    status: { 
        type: String, 
        enum: ['PENDING', 'SENT', 'EXECUTED', 'FAILED'], 
        default: 'PENDING' 
    },
    sentAt: { type: Date },
    executedAt: { type: Date }
}, { timestamps: true });

module.exports = mongoose.model('Command', CommandSchema);
