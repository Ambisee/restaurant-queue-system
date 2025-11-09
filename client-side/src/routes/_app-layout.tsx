import { Outlet, createFileRoute } from '@tanstack/react-router';
import { Dialog } from '@/components/ui/dialog';
import { useAppState } from '@/lib/app-state';
import { useEffect } from 'react';

export const Route = createFileRoute('/_app-layout')({
  component: AppLayout,
  head: () => ({
    meta: [{ title: 'MyRestaurant' }],
  }),
});

function AppLayout() {
  const openDialog = useAppState((state) => state.openDialog);

  const dialogContent = useAppState((state) => state.dialogContent);
  const setOpenDialog = useAppState((state) => state.setOpenDialog);

  return (
    <Dialog open={openDialog} onOpenChange={setOpenDialog}>
      <div className="h-0 min-h-svh w-screen">
        <div className="size-full px-4 flex flex-col justify-center items-center">
          <Outlet />
        </div>
      </div>
      {dialogContent}
    </Dialog>
  );
}
