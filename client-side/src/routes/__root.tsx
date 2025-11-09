import { TanStackDevtools } from '@tanstack/react-devtools';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { ReactQueryDevtoolsPanel } from '@tanstack/react-query-devtools';
import {
  HeadContent,
  Outlet,
  createRootRouteWithContext,
} from '@tanstack/react-router';
import { TanStackRouterDevtoolsPanel } from '@tanstack/react-router-devtools';
import type { AppState } from '@/lib/app-state';
import type { ReactNode } from 'react';
import { ThemeProvider } from '@/lib/theme/ThemeProviderContext';
import { Toaster } from '@/components/ui/sonner';

export const Route = createRootRouteWithContext<AppState>()({
  head: () => ({ meta: [{ title: 'MyRestaurant' }] }),
  component: () => (
    <DependencyInjector dependencies={dependencies}>
      <HeadContent />
      <Outlet />
    </DependencyInjector>
  ),
});

const queryClient = new QueryClient();
const dependencies = [
  (children: ReactNode) => (
    <>
      {children}
      <Toaster visibleToasts={1} />
      <TanStackDevtools
        config={{
          position: 'bottom-right',
        }}
        plugins={[
          {
            name: 'Tanstack Router',
            render: <TanStackRouterDevtoolsPanel />,
          },
          {
            name: 'Tanstack Query',
            render: <ReactQueryDevtoolsPanel />,
          },
        ]}
      />
    </>
  ),
  (children: ReactNode) => (
    <ThemeProvider
      defaultTheme="dark"
      storageKey="vite-ui-theme"
      children={children}
    />
  ),
  (children: ReactNode) => (
    <QueryClientProvider client={queryClient} children={children} />
  ),
];

function DependencyInjector(props: {
  children: ReactNode;
  dependencies: Array<(children: ReactNode) => ReactNode>;
}) {
  let wrappedComponent = props.children;
  for (const dependency of props.dependencies) {
    wrappedComponent = dependency(wrappedComponent);
  }

  return wrappedComponent;
}
