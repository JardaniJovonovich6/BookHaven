import API_CONFIG from '@/config/api.config';
import useMutation from '@/lib/hooks/useMutation';
import { useTravelerContext } from '@/lib/providers/travelers-context';
import { useRef } from 'react';
import { toast } from 'sonner';

function useAddTraveler(closeDialog) {
  const { travelers, setTravelers } = useTravelerContext();
  const saving = useRef(false);
  const { pending, mutate } = useMutation(
    API_CONFIG.TRAVELLER.ADD_TRAVELLER.URL,
    API_CONFIG.TRAVELLER.ADD_TRAVELLER.METHOD
  );

  async function addGuest(data) {
    if (saving.current) return;
    const traveler = { ...data, name: data.name.trim() };
    const alreadySaved = travelers.some((saved) =>
      saved.name?.trim().toLowerCase() === traveler.name.toLowerCase()
      && saved.dateOfBirth === traveler.dateOfBirth
      && saved.gender === traveler.gender
    );
    if (alreadySaved) {
      toast.info('This traveler is already saved. Select them from the list.');
      closeDialog(false);
      return;
    }
    saving.current = true;
    try {
      await mutate(traveler, {
      onSuccess: (response) => {
        setTravelers((prevTravellers) => [...prevTravellers, response.data]);
        toast('New guest added successfully', {
          type: 'success',
        });
        closeDialog(false);
      },
      onError: (error) => {
        toast('Could not save traveler', {
          type: 'error',
          description: error.message,
        });
      },
      });
    } finally {
      saving.current = false;
    }
  }

  return { pending, addGuest };

}

export default useAddTraveler;
