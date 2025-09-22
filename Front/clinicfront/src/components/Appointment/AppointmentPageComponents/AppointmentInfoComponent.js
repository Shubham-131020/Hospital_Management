// // src/components/EmployeeComponents/AssistantPage/AssistantPageComponents/AssistantInfoComponent.js
// import {ContainerForUserInformation} from "../../../AdditionalComponents/ContainerForUserInformation/ContainerForUserInformation";
// import React from "react";

// export const AssistantInfoComponent = (props) => {
//   return (
//     <ContainerForUserInformation
//       {...props}
//       userInformation={props.assistantInformation}
//       primaryTitleRole={"Assistant"}
//       firstName={true}
//       lastName={true}
//       // add/remove fields depending on what assistant has
//       // pesel={true}   // uncomment if assistants also have PESEL
//     />
//   );
// };

// export default AssistantInfoComponent;

// src/components/EmployeeComponents/AppointmentPage/AppointmentPageComponents/AppointmentInfoComponent.js
import { ContainerForUserInformation } from "../../../AdditionalComponents/ContainerForUserInformation/ContainerForUserInformation";
import React from "react";

export const AppointmentInfoComponent = (props) => {
  return (
    <ContainerForUserInformation
      {...props}
      userInformation={props.appointmentInformation}
      primaryTitleRole={"Appointment"}
      firstName={true} // if appointment includes patient name
      lastName={true} // if appointment includes patient name
      date={true} // if appointment has a scheduled date
      doctorName={true} // if appointment includes doctor info
      disease={true} // if appointment includes disease info
      duration={true} // if appointment includes duration
    />
  );
};

export default AppointmentInfoComponent;
