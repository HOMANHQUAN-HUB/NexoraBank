type IconProps = {
    size?: number;
};

export default function EyeOffIcon({ size = 18 }: IconProps) {
    return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none">
            <path d="M3 3l18 18" stroke="currentColor" strokeWidth="2" />
                <path
                    d="M10.5 10.7C10.2 11.1 10 11.6 10 12c0 1.1.9 2 2 2 .4 0 .9-.2 1.3-.5"
                    stroke="currentColor" strokeWidth="2"
                />
                <path
                    d="M12 5c-5.5 0-9 5.5-9 7 0 .5 1.8 3.2 4.9 4.9M21 12c0-.8-2.1-5.8-7.5-6.8"
                    stroke="currentColor" strokeWidth="2"
                />
        </svg>
    );
}