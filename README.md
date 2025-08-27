# AutoParts - Firebase Integration

This is a Firebase-powered version of the AutoParts inventory management system.

## Prerequisites

1. Node.js (v16 or later)
2. npm or yarn
3. Firebase account
4. Git

## Setup Instructions

### 1. Clone the Repository

```bash
git clone https://github.com/your-username/autoparts-firebase.git
cd autoparts-firebase
```

### 2. Set Up Firebase

1. Go to the [Firebase Console](https://console.firebase.google.com/)
2. Create a new project
3. Add a web app to your project
4. Copy the Firebase configuration object from the console
5. Update the `frontend/src/firebase-config.js` file with your Firebase configuration

### 3. Install Dependencies

```bash
cd frontend
npm install
```

### 4. Start the Development Server

```bash
npm run dev
```

This will start the development server at `http://localhost:3000`

## Project Structure

```
frontend/
  ├── public/            # Static files
  ├── src/
  │   ├── services/      # Firebase services
  │   ├── app.js         # Main application logic
  │   ├── main.js        # Application entry point
  │   └── firebase-config.js  # Firebase configuration
  ├── index.html         # Main HTML file
  └── package.json       # Frontend dependencies
```

## Available Scripts

- `npm run dev` - Start development server
- `npm run build` - Build for production
- `npm run preview` - Preview production build locally

## Deploying to Firebase Hosting

1. Install Firebase CLI:
   ```bash
   npm install -g firebase-tools
   ```

2. Login to Firebase:
   ```bash
   firebase login
   ```

3. Initialize Firebase in your project:
   ```bash
   firebase init
   ```
   - Select "Hosting"
   - Choose your Firebase project
   - Set `frontend/dist` as your public directory
   - Configure as a single-page app: Yes
   - Set up automatic builds: No

4. Build your project:
   ```bash
   npm run build
   ```

5. Deploy to Firebase:
   ```bash
   firebase deploy
   ```

## Security Rules

Make sure to set up appropriate security rules in the Firebase Console under "Firestore Database" > "Rules" tab.

## License

This project is licensed under the MIT License.
