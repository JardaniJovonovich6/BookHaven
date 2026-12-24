import { Button } from '@/components/ui/button';
import Icon from '@/components/ui/icon';
import API_CONFIG from '@/config/api.config';
import useMutation from '@/lib/hooks/useMutation';

import React from 'react';
import { toast } from 'sonner';

const InitiatePaymentsButton = ({ id, disabled }) => {
  const { mutate, pending } = useMutation(
    API_CONFIG.BOOKING.PAYMENT_BOOKING.URL(id),
    API_CONFIG.BOOKING.PAYMENT_BOOKING.METHOD
  );
  const initiatePayment = () => {
    mutate(null, {
      onSuccess: (response) => {
        window.location.href = response.data.sessionUrl;
      },
      onError: (error) => {
        toast('Error: ' + error.status, {
          type: 'error',
          description: error.message,
        });
      },
    });
  };

  return (
    <Button
      onClick={initiatePayment}
      size="lg"
      disabled={disabled || pending}
      className="h-12 w-full rounded-xl text-base font-semibold"
    >
      <Icon size="30" icon="shield" />
      {pending ? 'Opening Stripe…' : 'Continue to payment'}
    </Button>
  );
};

export default InitiatePaymentsButton;
