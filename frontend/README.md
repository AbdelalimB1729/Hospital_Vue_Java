# Hospital Management System - Frontend

This is the Vue.js frontend for the Hospital Management System.

## Features

- **Modern Vue.js 3** with Composition API
- **Vite** for fast development and building
- **Vue Router** for navigation
- **Pinia** for state management
- **Tailwind CSS** for styling
- **Responsive Design** for desktop and tablet
- **JWT Authentication** integration
- **Role-based UI** (Admin, Doctor, Receptionist)

## Prerequisites

- Node.js 18 or higher
- npm or yarn

## Quick Start

1. **Navigate to the frontend directory:**
   ```bash
   cd frontend
   ```

2. **Install dependencies:**
   ```bash
   npm install
   ```

3. **Start the development server:**
   ```bash
   npm run dev
   ```

4. **Access the application:**
   - Frontend: `http://localhost:5173`
   - Make sure the backend is running on `http://localhost:8080`

## Project Structure

```
frontend/
├── public/                 # Static assets
├── src/
│   ├── components/         # Reusable Vue components
│   ├── router/            # Vue Router configuration
│   ├── stores/            # Pinia state management
│   ├── views/             # Page components
│   ├── App.vue            # Root component
│   ├── main.js            # Application entry point
│   └── style.css          # Global styles
├── index.html             # HTML template
├── package.json           # Dependencies and scripts
├── vite.config.js         # Vite configuration
├── tailwind.config.js     # Tailwind CSS configuration
└── postcss.config.js      # PostCSS configuration
```

## Available Scripts

- `npm run dev` - Start development server
- `npm run build` - Build for production
- `npm run preview` - Preview production build
- `npm run lint` - Run ESLint

## Features Overview

### Authentication
- Login/logout functionality
- JWT token management
- Role-based access control
- Automatic token refresh

### Dashboard
- Overview statistics
- Quick action buttons
- Role-specific information

### Patient Management
- View patient list
- Add new patients
- Edit patient information
- Search and filter patients
- Delete patients

### Navigation
- Responsive navigation bar
- Role-based menu items
- Active route highlighting

## Components

### Layout Component
- Main application layout
- Navigation bar
- User information display
- Logout functionality

### Authentication
- Login form with validation
- Error handling
- Demo credentials display

### Patient Management
- Patient list with search
- Add/Edit patient modal
- Patient information display

## Styling

The application uses Tailwind CSS for styling with custom components:

- `.btn-primary` - Primary action buttons
- `.btn-secondary` - Secondary action buttons
- `.btn-danger` - Dangerous action buttons
- `.input-field` - Form input fields
- `.card` - Card containers

## State Management

The application uses Pinia for state management:

### Auth Store
- User authentication state
- JWT token management
- Login/logout functions
- User information

## API Integration

The frontend communicates with the backend API:

- Base URL: `http://localhost:8080`
- JWT authentication headers
- Error handling
- Loading states

## Development

### Adding New Components
1. Create component in `src/components/`
2. Import and use in views
3. Follow Vue 3 Composition API patterns

### Adding New Views
1. Create view in `src/views/`
2. Add route in `src/router/index.js`
3. Update navigation if needed

### Styling
- Use Tailwind CSS classes
- Create custom components in `style.css`
- Follow responsive design principles

## Build and Deployment

### Development Build
```bash
npm run dev
```

### Production Build
```bash
npm run build
```

### Preview Production Build
```bash
npm run preview
```

## Configuration

### Vite Configuration
- Development server on port 5173
- API proxy to backend
- Vue plugin configuration

### Tailwind Configuration
- Custom color scheme
- Responsive breakpoints
- Component utilities

## Troubleshooting

1. **Backend not running**: Make sure the Spring Boot backend is running on port 8080
2. **CORS issues**: Check backend CORS configuration
3. **Authentication issues**: Verify JWT token handling
4. **Build issues**: Clear node_modules and reinstall dependencies

## Browser Support

- Modern browsers (Chrome, Firefox, Safari, Edge)
- ES6+ support required
- Responsive design for desktop and tablet

## Contributing

1. Follow Vue 3 Composition API patterns
2. Use TypeScript for better type safety (optional)
3. Follow the existing code structure
4. Add proper error handling
5. Test on different screen sizes
