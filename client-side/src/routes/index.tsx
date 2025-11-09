import { createFileRoute, redirect } from '@tanstack/react-router';

export const Route = createFileRoute('/')({
  component: () => <></>,
  beforeLoad: ({ location }) => {
    if (location.pathname === '/') {
      throw redirect({ to: '/create-reservation', replace: true });
    }
  },
});
