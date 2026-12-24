export const BOOKING_STATUS = {
  CONFIRMED: 'CONFIRMED',
  CANCELLED: 'CANCELLED',
  EXPIRED: 'EXPIRED',
  ERROR: 'ERROR',
  PROCESSING: 'PROCESSING',
  MAX_RETRIES_EXCEEDED: 'MAX_RETRIES_EXCEEDED',
};

export const PAYMENT_STATUS_CONFIG = {
  [BOOKING_STATUS.PROCESSING]: {
    title: 'Processing Your Payment',
    className: '',
    description:
      'We’re waiting for confirmation from the payment provider.',
    // icon: <LoadingBar />,
  },
  [BOOKING_STATUS.CONFIRMED]: {
    title: 'Payment Successful',
    className: 'text-green-600',
    description:
      'Your booking is confirmed. Find your stay details in My Bookings.',
    // icon: <BellElectricIcon />
  },
  [BOOKING_STATUS.ERROR]: {
    className: 'text-red-600',
    title: 'Payment status unavailable',
    description: 'Check your booking history before attempting another payment.',
    // icon: <Building2Icon />
  },
  [BOOKING_STATUS.CANCELLED]: {
    className: 'text-amber-600',
    title: 'Payment Cancelled',
    description:
      'Your payment was cancelled. If this was a mistake, please try again.',
    // icon: <CandyCane />
  },
  [BOOKING_STATUS.EXPIRED]: {
    className: 'text-gray-600',
    title: 'Payment Expired',
    description:
      'Your payment session has expired. Please initiate a new payment.',
    // icon: <Rocket />
  },
  [BOOKING_STATUS.MAX_RETRIES_EXCEEDED]: {
    className: 'text-orange-600',
    title: 'Payment Processing Failed',
    description:
      'We were unable to process your payment at this time. Please contact our support team for further assistance.',
    // icon: <PlaneTakeoffIcon />
  },
};
