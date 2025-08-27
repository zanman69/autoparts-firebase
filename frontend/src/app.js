import { partService } from './services/firebaseService';

export function renderApp(container, initialState = {}) {
  // Main application layout
  container.innerHTML = `
    <div class="app-container">
      <header class="app-header">
        <h1>AutoParts Dashboard</h1>
        <nav>
          <button id="refreshBtn">Refresh Data</button>
        </nav>
      </header>
      
      <main class="app-main">
        <section class="parts-section">
          <h2>Parts Inventory</h2>
          <div id="partsList" class="parts-grid">
            ${renderParts(initialState.parts || [])}
          </div>
        </section>
      </main>
      
      <footer class="app-footer">
        <p>AutoParts Dashboard &copy; ${new Date().getFullYear()}</p>
      </footer>
    </div>
  `;

  // Add event listeners
  document.getElementById('refreshBtn').addEventListener('click', async () => {
    try {
      const parts = await partService.getAll();
      document.getElementById('partsList').innerHTML = renderParts(parts);
    } catch (error) {
      console.error('Error refreshing parts:', error);
      alert('Failed to refresh parts. Check console for details.');
    }
  });
}

function renderParts(parts) {
  if (!parts || parts.length === 0) {
    return '<div class="no-data">No parts found</div>';
  }
  
  return `
    <table class="parts-table">
      <thead>
        <tr>
          <th>Part Number</th>
          <th>Description</th>
          <th>Quantity</th>
          <th>Price</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        ${parts.map(part => `
          <tr>
            <td>${part.partNumber || 'N/A'}</td>
            <td>${part.description || 'N/A'}</td>
            <td>${part.quantity || 0}</td>
            <td>$${(part.price || 0).toFixed(2)}</td>
            <td>
              <button class="btn-edit" data-id="${part.id}">Edit</button>
              <button class="btn-delete" data-id="${part.id}">Delete</button>
            </td>
          </tr>
        `).join('')}
      </tbody>
    </table>
  `;
}

// Add event delegation for dynamic elements
document.addEventListener('click', async (e) => {
  if (e.target.matches('.btn-delete')) {
    const partId = e.target.dataset.id;
    if (confirm('Are you sure you want to delete this part?')) {
      try {
        await partService.delete(partId);
        e.target.closest('tr').remove();
      } catch (error) {
        console.error('Error deleting part:', error);
        alert('Failed to delete part. Check console for details.');
      }
    }
  } else if (e.target.matches('.btn-edit')) {
    const partId = e.target.dataset.id;
    // Implement edit functionality
    console.log('Edit part:', partId);
  }
});
