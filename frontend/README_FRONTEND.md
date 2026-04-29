# Frontend Setup Guide

## Quick Start

### 1. Prerequisites

- Node.js 16+ installed
- npm 8+ installed

### 2. Install Dependencies

```bash
# Navigate to frontend folder
cd frontend/appointment-management-frontend

# Install all dependencies
npm install
```

### 3. Start Development Server

```bash
npm start
```

The application will open automatically at: `http://localhost:3000`

### 4. Build for Production

```bash
npm run build
```

Production-ready files will be in the `build/` directory.

## Available Scripts

### `npm start`

Runs the app in development mode.

- Open http://localhost:3000 to view it in the browser
- The page will reload when you make changes

### `npm test`

Launches the test runner in interactive watch mode

### `npm run build`

Builds the app for production to the build folder

## Project Structure

```
src/
├── components/
│   ├── AddAppointmentForm.jsx      - Form to add new appointment
│   ├── AddAppointmentForm.css
│   ├── AppointmentList.jsx         - Display list of appointments
│   └── AppointmentList.css
├── pages/
│   ├── MainPage.jsx                - Main application page
│   └── MainPage.css
├── services/
│   └── api.js                      - API communication service
├── App.jsx                         - Main App component
├── App.css
├── index.js                        - Entry point
└── index.css
```

## Configuration

### Backend API URL

Edit `src/services/api.js` to change backend URL:

```javascript
const API_BASE_URL = "http://localhost:8080/api";
```

## Features

### Main Page

- Display all appointments for the user
- Show appointment details (name, location, time, duration)
- Display reminders for each appointment
- Delete button for each appointment
- Refresh button to reload appointments

### Add Appointment Form

- Input fields for appointment details:
  - **Name** (required)
  - **Location** (optional)
  - **Start Time** (required)
  - **End Time** (required)
- Client-side validation:
  - Name cannot be empty
  - End time must be after start time
  - Required fields validation
- Error messages for validation failures
- Submit and Cancel buttons

### Appointment List

- Grid layout responsive design
- Card-based display for each appointment
- Color-coded reminders by type
- Delete button for removing appointments
- Shows appointment ID for reference
- Duration calculation and display

## Usage

### 1. View Appointments

- Application loads appointments automatically when started
- Default user: USER001
- Appointments displayed in card format

### 2. Add New Appointment

1. Click "➕ Add Calendar Appointment" button
2. Fill in the appointment form:
   - **Name**: Enter appointment title (required)
   - **Location**: Enter meeting location (optional)
   - **Start Time**: Select start date and time
   - **End Time**: Select end date and time
3. Click "✓ Create Appointment"
4. Appointment will be added and list will refresh

### 3. View Appointment Details

- Each card shows:
  - Appointment name and location
  - Start and end times (formatted as dd/MM/yyyy HH:mm:ss)
  - Duration (e.g., "1h 30m")
  - Associated reminders with type and time

### 4. Delete Appointment

1. Click the 🗑️ button on the appointment card
2. Confirm deletion in the dialog
3. Appointment will be removed

### 5. Refresh Appointments

- Click "🔄 Refresh" button to reload appointments from server

## Styling

### Design System

- **Colors**:
  - Primary: #667eea (purple)
  - Secondary: #764ba2 (dark purple)
  - Success: #4CAF50 (green)
  - Error: #f44336 (red)
  - Info: #008CBA (blue)

- **Spacing**: 20px base unit
- **Border Radius**: 8-12px for rounded corners
- **Shadows**: Subtle drop shadows for depth

### Responsive Design

- Mobile-first approach
- Breakpoints: 480px, 768px, 1200px
- Flexible grid layout
- Touch-friendly buttons

## Troubleshooting

### "Cannot connect to backend"

**Error**: `Error: Network Error`

- Ensure backend is running at `http://localhost:8080`
- Check `src/services/api.js` for correct API URL
- Verify CORS is enabled in backend

### "No appointments displayed"

- Check browser console for errors
- Verify user ID: `USER001`
- Check backend is returning data via browser's Network tab

### "npm install fails"

- Clear cache: `npm cache clean --force`
- Delete node_modules: `rm -rf node_modules`
- Try again: `npm install`

### Port 3000 already in use

- Kill process: `lsof -i :3000` (Mac/Linux) or `netstat -ano | findstr :3000` (Windows)
- Change port: `PORT=3001 npm start`

## Performance Optimization

### Currently Implemented

1. Component-based architecture for reusability
2. React hooks for state management
3. Conditional rendering to avoid unnecessary DOM elements
4. CSS animations for smooth transitions
5. Image optimization and lazy loading ready

### Future Optimizations

1. Code splitting
2. Memoization of components
3. Virtual scrolling for large lists
4. Service worker for offline support
5. Progressive Web App (PWA) capabilities

## Browser Support

- Chrome (latest)
- Firefox (latest)
- Safari (latest)
- Edge (latest)

## Development Tools

### IDE Setup (VS Code)

1. Install ES7+ React/Redux/React-Native snippets
2. Install Prettier for code formatting
3. Install ESLint for code quality

### Browser DevTools

- React Developer Tools extension
- Redux DevTools (if using Redux in future)
- Network inspection for API calls

## Deployment

### Deploy to Netlify

1. Build: `npm run build`
2. Connect GitHub repository to Netlify
3. Set build command: `npm run build`
4. Set publish directory: `build`

### Deploy to Vercel

1. Push code to GitHub
2. Connect to Vercel
3. Automatic deployment on push

### Deploy to Static Hosting

1. Build: `npm run build`
2. Upload `build/` folder to your hosting service
3. Configure environment variables if needed

## Environment Variables

Create `.env` file in frontend root:

```
REACT_APP_API_URL=http://localhost:8080/api
```

Access in code: `process.env.REACT_APP_API_URL`

## Testing

### Run Tests

```bash
npm test
```

### Write Tests

- Create `.test.js` files next to components
- Use Jest and React Testing Library
- Run tests with `npm test`

---

Need help? Check the main README.md file or backend documentation.
