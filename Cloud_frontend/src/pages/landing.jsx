import { useClerk, useUser } from "@clerk/react";
import { features, pricingPlans, testimonials } from "../assets/data";
import CTASection from "../components/landing/CTASection";
import FeaturesSection from "../components/landing/FeatureSection";
import Footer from "../components/landing/Footer";
import HeroSection from "../components/landing/HeroSection";
import PricingSection from "../components/landing/PricingSection";
import TestimonialsSection from "../components/landing/TestimonialsSection";
import { useNavigate } from "react-router-dom";
import { useEffect } from "react";

const Landing = () => {
    const { openSignIn, openSignUp } = useClerk();
    const { isSignedIn } = useUser();
    const navigate = useNavigate();

    useEffect(() => {
        if (isSignedIn) {
            navigate("/dashboard");
        }
    }, [isSignedIn, navigate]);

    return (
        <div className="landing-page bg-gradient-to-b from-gray-50 to-gray-100" >
            {/* Hero Section*/}
            <HeroSection openSignIn={openSignIn} openSignUp={openSignUp} />


            {/* Feature Section*/}
            <FeaturesSection features={features} />


            {/* Pricing Section*/}
            <PricingSection pricingPlans={pricingPlans} openSignUp={openSignUp} />


            {/* Testimonials Section*/}
            <TestimonialsSection testimonials={testimonials} />


            {/* CTA(Call to action) Section*/}
            <CTASection openSignUp={openSignUp} />


            {/* Footer Section*/}
            <Footer />


        </div>
    )
}
export default Landing;