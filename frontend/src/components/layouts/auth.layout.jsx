import BookHavenBrand from '../bookhaven-brand';

const AuthLayout = ({ children, title, description }) => {
  return (
    <div className="w-full my-10 sm:my-20 flex items-center justify-center">
      <div className=" w-full md:max-w-md sm:mx-auto rounded-lg shadow-md p-4 sm:p-6">
        <div className="flex flex-col gap-3 justify-center items-center">
          <BookHavenBrand />
          <h1 className='text-xl font-semibold text-center'>{title}</h1>
          <p className='text-sm text-center'>{description}</p>
          {children}
        </div>
      </div>
    </div>
  );
};

export default AuthLayout;
