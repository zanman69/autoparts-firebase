import { partService } from './services/firebaseService';
import { renderApp } from './app';

// Initialize the application when the DOM is fully loaded
document.addEventListener('DOMContentLoaded', async () => {
  try {
    // Initialize your app here
    const appContainer = document.getElementById('app');
    
    // Example: Fetch parts data
    const parts = await partService.getAll();
    console.log('Loaded parts:', parts);
    
    // Render the main application
    renderApp(appContainer, { parts });
    
  } catch (error) {
    console.error('Error initializing application:', error);
    document.getElementById('app').innerHTML = `
      <div class="error">
        <h2>Application Error</h2>
        <p>${error.message}</p>
        <p>Please check the console for more details.</p>
      </div>
    `;
  }
});
