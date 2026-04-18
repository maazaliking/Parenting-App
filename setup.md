# Project Ghost-Guardian Setup Script

## Backend Setup
cd backend
npm install
# Create .env file from .env.example and add your MongoDB URI and FCM Service Account JSON
cp .env.example .env
npm start

## Android Child App Setup
# 1. Open 'child-app' in Android Studio.
# 2. Add 'google-services.json' to the 'app' folder.
# 3. Build and run on a target device.
# 4. Manually enable:
#    - Device Administrator
#    - Accessibility Service
#    - Usage Access

## Parent App (React Native) Setup
cd parent-app
npm install
npx react-native run-android # or run-ios
