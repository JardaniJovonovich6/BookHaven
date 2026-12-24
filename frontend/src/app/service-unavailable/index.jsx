import React from 'react';
import { Link, useSearchParams } from 'react-router';
import { Button } from '@/components/ui/button';

const ServiceUnavailablePage = () => {
  const [searchParams] = useSearchParams();
  const serviceName = searchParams.get('service') || 'This service';

  return (
    <div className="container my-16 flex flex-col items-center justify-center text-center">
      <div className="max-w-md rounded-xl border border-border bg-card p-8 shadow-sm">
        <h1 className="text-2xl font-bold text-foreground">
          Service Not Available
        </h1>
        <p className="mt-3 text-sm text-muted-foreground">
          {serviceName} is currently in development and not available yet.
        </p>
        <Button asChild className="mt-6">
          <Link to="/">Back to Stays</Link>
        </Button>
      </div>
    </div>
  );
};

export default ServiceUnavailablePage;
