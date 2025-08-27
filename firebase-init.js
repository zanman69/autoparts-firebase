// This script initializes the Firebase database with sample data
// Run with: node firebase-init.js

const { initializeApp } = require('firebase/app');
const { getFirestore, collection, addDoc } = require('firebase/firestore');

// Your web app's Firebase configuration
const firebaseConfig = {
  apiKey: "YOUR_API_KEY",
  authDomain: "YOUR_PROJECT_ID.firebaseapp.com",
  projectId: "YOUR_PROJECT_ID",
  storageBucket: "YOUR_PROJECT_ID.appspot.com",
  messagingSenderId: "YOUR_MESSAGING_SENDER_ID",
  appId: "YOUR_APP_ID"
};

// Initialize Firebase
const app = initializeApp(firebaseConfig);
const db = getFirestore(app);

// Sample data
const sampleParts = [
  {
    partNumber: 'ABC123',
    description: 'Brake Pads',
    quantity: 25,
    price: 49.99,
    category: 'Brakes',
    location: 'A1',
    minQuantity: 10,
    supplier: 'ACME Parts'
  },
  {
    partNumber: 'DEF456',
    description: 'Oil Filter',
    quantity: 50,
    price: 12.99,
    category: 'Engine',
    location: 'B2',
    minQuantity: 20,
    supplier: 'AutoPro'
  },
  {
    partNumber: 'GHI789',
    description: 'Air Filter',
    quantity: 30,
    price: 18.99,
    category: 'Engine',
    location: 'B3',
    minQuantity: 15,
    supplier: 'FilterTech'
  }
];

async function initializeDatabase() {
  try {
    console.log('Initializing database with sample data...');
    
    // Add sample parts
    const partsCollection = collection(db, 'parts');
    for (const part of sampleParts) {
      await addDoc(partsCollection, part);
    }
    
    console.log('Database initialized successfully!');
    process.exit(0);
  } catch (error) {
    console.error('Error initializing database:', error);
    process.exit(1);
  }
}

initializeDatabase();
