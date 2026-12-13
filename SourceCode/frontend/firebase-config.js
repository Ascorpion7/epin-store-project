import { initializeApp } from "https://www.gstatic.com/firebasejs/11.0.2/firebase-app.js";
import { getAuth } from "https://www.gstatic.com/firebasejs/11.0.2/firebase-auth.js";

const firebaseConfig = {
    apiKey: "AIzaSyAxNK-ZjMoUenL4kEaGKQACod-nyOMp9qk",
    authDomain: "epin-store.firebaseapp.com",
    projectId: "epin-store",
    storageBucket: "epin-store.firebasestorage.app",
    messagingSenderId: "148388434068",
    appId: "1:148388434068:web:9c6cb29b4aafc493aae481"
};

const app = initializeApp(firebaseConfig);
export const auth = getAuth(app);
export const API_BASE_URL = "http://localhost:8080/api";