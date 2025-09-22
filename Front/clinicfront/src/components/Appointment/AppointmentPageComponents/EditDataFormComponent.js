// src/components/EmployeeComponents/AppointmentPage/AppointmentPageComponents/EditAppointmentFormComponent.js
import { Grid, Typography } from "@material-ui/core";
import { FormForInputUserInformation } from "../../../AdditionalComponents/FormForInputUserInfo/FormForInputUserInformation";
import React from "react";
import ContainerForFormForInputUserInformation from "../../../AdditionalComponents/FormForInputUserInfo/ContainerForFormForInputUserInformation";

export const EditAppointmentFormComponent = (props) => {
  const { appointmentInformation, fetchRequest } = props;

  return (
    <Grid item>
      <Typography align="center" variant="h6">
        Fill or change only fields you want to update for the appointment
      </Typography>
      <br />
      <ContainerForFormForInputUserInformation
        userInformation={appointmentInformation}
        fetchRequest={fetchRequest}
        primaryLabel="Edit Appointment"
        // Show only fields relevant to appointments
        showDoctorForm={true}
        showPeselForm={true} // PESEL for patient
        showDateForm={true}
        showDiseaseForm={true}
        showDurationForm={true}
        showPhotoURLForm={false} // Probably not needed for appointments
        showEmailForm={false}
        showPasswordForm={false}
        showFirstNameForm={false}
        showLastNameForm={false}
      >
        {({
          onSubmit,
          showDoctorForm,
          showPeselForm,
          showDateForm,
          showDiseaseForm,
          showDurationForm,
          submitButtonAvailable,
          validation,
          handleChange,
          setIsCorrectInputInForms,
          userInformation,
        }) => (
          <FormForInputUserInformation
            onSubmit={onSubmit}
            primaryLabel="Edit Appointment"
            showDoctorForm={showDoctorForm}
            showPeselForm={showPeselForm}
            showDateForm={showDateForm}
            showDiseaseForm={showDiseaseForm}
            showDurationForm={showDurationForm}
            submitButtonAvailable={submitButtonAvailable}
            validation={validation}
            handleChange={handleChange}
            setIsCorrectInputInForms={setIsCorrectInputInForms}
            userInformation={userInformation}
          />
        )}
      </ContainerForFormForInputUserInformation>
    </Grid>
  );
};

export default EditAppointmentFormComponent;
