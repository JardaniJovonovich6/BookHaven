import { useCallback, useEffect, useRef, useState } from 'react';
import axiosInstance from '../axios-instance';

export default function useQuery({ url, options = {} }) {
  const optionsKey = JSON.stringify(options);
  const key = JSON.stringify([url, optionsKey]);
  const active = useRef(null);
  const [state, setState] = useState(null);

  const fetchData = useCallback(async () => {
    if (!url) return;
    active.current?.abort();
    const controller = new AbortController();
    active.current = controller;
    setState({ key, data: null, pending: true, error: null });
    try {
      const response = await axiosInstance(url, { ...JSON.parse(optionsKey), signal: controller.signal });
      if (!controller.signal.aborted) setState({ key, data: response.data, pending: false, error: null });
    } catch (error) {
      if (!controller.signal.aborted) setState({ key, data: null, pending: false, error });
    }
  }, [key, url, optionsKey]);

  useEffect(() => {
    fetchData();
    return () => active.current?.abort();
  }, [fetchData]);

  return {
    ...(state?.key === key ? state : { data: null, pending: Boolean(url), error: null }),
    refetchQuery: fetchData,
  };
}
